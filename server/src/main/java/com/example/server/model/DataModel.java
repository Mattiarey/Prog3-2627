package com.example.server.model;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DataModel {
    public enum ServerOperation {
        INITIALIZATION("op-init"),
        LOGIN("op-login"),
        POLLING("op-poll"),
        ADDING("op-add"),
        DELETING("op-del"),
        DISCONNECTING("op-disc"),
        ERROR("op-err");

        private final String styleClass;

        ServerOperation(String styleClass) {
            this.styleClass = styleClass;
        }

        public String getStyleClass() {
            return styleClass;
        }
    }

    private static final String STORAGE_DIRECTORY = "Data";

    private final ArrayList<MailBox>storedMailBoxes;
    private final ListProperty<MailBox>selectedInboxMails;
    private final ListProperty<String>currentMailProperty;
    private final ObservableList<Label>terminalList;

    private Persistenza persistenza;
    private final ReadWriteLock listLock;
    private final Map<String, ReentrantReadWriteLock> mailboxLocks;

    public DataModel() {
        storedMailBoxes = new ArrayList<>();
        this.mailboxLocks = new ConcurrentHashMap<>();
        this.listLock = new ReentrantReadWriteLock(true);
        selectedInboxMails = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentMailProperty = new SimpleListProperty<>(FXCollections.observableArrayList());
        terminalList = FXCollections.observableArrayList();
    }

    public ListProperty<MailBox>getSelectedInboxProperty() {
        return selectedInboxMails;
    }

    public ListProperty<String>getCurrentMailProperty() {
        return currentMailProperty;
    }

    public ObservableList<Label>getTerminalListProperty() {
        return terminalList;
    }

    public int getMailBoxSize() {
        listLock.readLock().lock();
        try {
            return storedMailBoxes.size();
        } finally {
            listLock.readLock().unlock();
        }
    }

    public void setIsRead(String mailId, String user, boolean isRead) {
        String normalizedUser = normalizeEmail(user);
        MailBox mb = findMailBox(normalizedUser);
        if (mb == null || persistenza == null || mailId == null) {
            return;
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            for (Email mail : mb.getMails()) {
                if (mail.getId().equals(mailId)) {
                    boolean previousState = mail.getIsRead();
                    if (previousState == isRead) {
                        return;
                    }
                    mail.setIsRead(isRead);
                    try {
                        persistenza.saveMailbox(mb);
                    } catch (IOException e) {
                        mail.setIsRead(previousState);
                        addLog(ServerOperation.ERROR, "Errore salvataggio stato lettura per " + normalizedUser + ": " + e.getMessage());
                    }
                    return;
                }
            }
        } finally {
            boxLock.writeLock().unlock();
        }
    }

    public String getLastEmailId(String user) {
        String normalizedUser = normalizeEmail(user);
        MailBox mb = findMailBox(normalizedUser);
        if (mb == null) {
            return "-1";
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.readLock().lock();
        try {
            int maxId = -1;
            for (Email email : mb.getMails()) {
                try {
                    int currentId = Integer.parseInt(email.getId().trim());
                    if (currentId > maxId) {
                        maxId = currentId;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return String.valueOf(maxId);
        } finally {
            boxLock.readLock().unlock();
        }
    }

    public String getNextEmailId(String user) {
        String lastId = getLastEmailId(user);
        try {
            int next = Integer.parseInt(lastId.trim()) + 1;
            return next <= 0 ? "1" : String.valueOf(next);
        } catch (NumberFormatException e) {
            return "1";
        }
    }

    public List<Email> getUserMails(String userMail, String id) {
        String normalizedUser = normalizeEmail(userMail);
        MailBox lookingBox = findMailBox(normalizedUser);
        if (lookingBox == null) {
            return null;
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.readLock().lock();
        try {
            return lookingBox.getMailsNotDownloaded(id);
        } finally {
            boxLock.readLock().unlock();
        }
    }

    public boolean addMailToMailBox(String userMail, String messageId, String from, String to, String cc, String subject, String body, boolean isRead) {
        String normalizedUser = normalizeEmail(userMail);
        MailBox lookingBox = findMailBox(normalizedUser);
        if (lookingBox == null || persistenza == null) {
            return false;
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            lookingBox.addMail(messageId, from, to, cc, subject, body, isRead);
            try {
                persistenza.saveMailbox(lookingBox);
                return true;
            } catch (IOException e) {
                List<Email> mails = lookingBox.getMails();
                if (!mails.isEmpty()) {
                    mails.removeLast();
                }
                addLog(ServerOperation.ERROR, "Errore salvataggio email su disco per " + normalizedUser + ": " + e.getMessage());
                return false;
            }
        } finally {
            boxLock.writeLock().unlock();
        }
    }

    public boolean deleteMailFromMailBox(String userMail, String messageId) {
        String normalizedUser = normalizeEmail(userMail);
        MailBox lookingBox = findMailBox(normalizedUser);
        if (lookingBox == null || persistenza == null || messageId == null) {
            return false;
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            List<Email> mails = lookingBox.getMails();
            for (int i = 0; i < mails.size(); i++) {
                Email mail = mails.get(i);
                if (mail.getId().equals(messageId)) {
                    mails.remove(i);
                    try {
                        persistenza.saveMailbox(lookingBox);
                        return true;
                    } catch (IOException e) {
                        mails.add(i, mail);
                        addLog(ServerOperation.ERROR, "Errore aggiornamento file dopo eliminazione per " + normalizedUser + ": " + e.getMessage());
                        return false;
                    }
                }
            }
            return false;
        } finally {
            boxLock.writeLock().unlock();
        }
    }

    public boolean checkUserMail(String userMail) {
        return findMailBox(userMail) != null;
    }

    public void initializeData() {
        addLog(ServerOperation.INITIALIZATION, "Inizializzazione server - Carico le inbox degli account");
        try {
            this.persistenza = new Persistenza(STORAGE_DIRECTORY);
            loadMailBoxes();
            displayMailBox();
            addLog(ServerOperation.INITIALIZATION, "Mailbox caricate (" + getMailBoxSize() + ") - In attesa di client");
        } catch (IOException e) {
            addLog(ServerOperation.ERROR, "Errore critico inizializzazione persistenza: " + e.getMessage());
        }
    }

    private void displayMailBox() {
        List<MailBox> snapshot;
        listLock.readLock().lock();
        try {
            snapshot = new ArrayList<>(storedMailBoxes);
        } finally {
            listLock.readLock().unlock();
        }
        Platform.runLater(() -> selectedInboxMails.setAll(snapshot));
    }

    private void loadMailBoxes() throws IOException {
        List<String> accountEmails = persistenza.getAllMailName();
        for (String emailAddr : accountEmails) {
            try {
                MailBox mailBox = persistenza.getMailbox(emailAddr);
                String normalizedMail = normalizeEmail(mailBox.getMailBoxEmail());
                if (normalizedMail != null && !normalizedMail.isEmpty()) {
                    listLock.writeLock().lock();
                    try {
                        storedMailBoxes.add(mailBox);
                    } finally {
                        listLock.writeLock().unlock();
                    }
                    getLockFor(normalizedMail);
                }
            } catch (IOException | ParseException | IllegalArgumentException e) {
                addLog(ServerOperation.ERROR, "Impossibile caricare la mailbox per " + emailAddr + ": " + e.getMessage());
            }
        }
    }

    public enum ServerOperation {
        INITIALIZATION("op-init"),
        LOGIN("op-login"),
        POLLING("op-poll"),
        ADDING("op-add"),
        DELETING("op-del"),
        DISCONNECTING("op-disc");

        private final String styleClass;

        ServerOperation(String styleClass) {
            this.styleClass = styleClass;
        }

        public String getStyleClass() {
            return styleClass;
        }
    }

    public void addLog(ServerOperation operation, String message) {
        Platform.runLater(() -> {
            Label row = new Label(message);
            row.getStyleClass().add(operation.getStyleClass());
            terminalList.add(row);
        });
    }
    private MailBox findMailBox(String userMail) {
        String normalized = normalizeEmail(userMail);
        if (normalized == null || normalized.isEmpty()) {
            return null;
        }

        listLock.readLock().lock();
        try {
            for (MailBox mb : storedMailBoxes) {
                if (normalized.equals(normalizeEmail(mb.getMailBoxEmail()))) {
                    return mb;
                }
            }
        } finally {
            listLock.readLock().unlock();
        }
        return null;
    }
    public boolean registerMailBox(String name, String userMail) {
        String normalizedMail = normalizeEmail(userMail);
        if (persistenza == null || normalizedMail == null || normalizedMail.isEmpty() || name == null || name.isBlank()) {
            return false;
        }

        MailBox newMailBox = new MailBox(name.trim(), normalizedMail);

        listLock.writeLock().lock();
        try {
            for (MailBox existing : storedMailBoxes) {
                if (normalizedMail.equals(normalizeEmail(existing.getMailBoxEmail()))) {
                    return false;
                }
            }
            storedMailBoxes.add(newMailBox);
        } finally {
            listLock.writeLock().unlock();
        }

        ReentrantReadWriteLock boxLock = getLockFor(normalizedMail);
        // questa è la parte più rischiosa, ma non si poteva fare altrimenti credo
        // se un altro thread richiede listlock quando ha già boxlock scoppia tutto
        boxLock.writeLock().lock();
        try {
            persistenza.saveMailbox(newMailBox);
            Platform.runLater(() -> selectedInboxMails.add(newMailBox));
            return true;
        } catch (IOException | IllegalArgumentException e) {
            listLock.writeLock().lock();
            try {
                storedMailBoxes.remove(newMailBox);
            } finally {
                listLock.writeLock().unlock();
            }
            mailboxLocks.remove(normalizedMail);
            addLog(ServerOperation.ERROR, "Errore creazione file account per " + normalizedMail + ": " + e.getMessage());
            return false;
        } finally {
            boxLock.writeLock().unlock();
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }
    private ReentrantReadWriteLock getLockFor(String normalizedEmail) {
        return mailboxLocks.computeIfAbsent(normalizedEmail, k -> new ReentrantReadWriteLock(true));
    }
}