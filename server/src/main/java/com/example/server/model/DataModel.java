package com.example.server.model;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DataModel {

    private final Map<String, MailBox> storedMailBoxes;
    private final ListProperty<MailBox> selectedInboxMails;
    private final ListProperty<String> currentMailProperty;
    private final ObservableList<Label> terminalList;

    private Persistency persistency;
    //private final ReadWriteLock listLock;
    private final Map<String, ReentrantReadWriteLock> mailboxLocks;

    public DataModel() {
        storedMailBoxes = new ConcurrentHashMap<>();
        this.mailboxLocks = new ConcurrentHashMap<>();
        //this.listLock = new ReentrantReadWriteLock(true);
        selectedInboxMails = new SimpleListProperty<>(FXCollections.observableArrayList());
        currentMailProperty = new SimpleListProperty<>(FXCollections.observableArrayList());
        terminalList = FXCollections.observableArrayList();
    }

    public ListProperty<MailBox> getSelectedInboxProperty() {
        return selectedInboxMails;
    }

    public ListProperty<String> getCurrentMailProperty() {
        return currentMailProperty;
    }

    public ObservableList<Label> getTerminalListProperty() {
        return terminalList;
    }

    public int getMailBoxSize() {
        return storedMailBoxes.size();
    }

    public void setIsRead(String mailId, String user, boolean isRead) {
        String normalizedUser = normalizeEmail(user);
        MailBox mb = findMailBox(normalizedUser);
        if (mb == null || persistency == null || mailId == null)
            return;

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            for (Email mail : mb.getMails()) {
                if (mail != null && mailId.equals(mail.getId())) {
                    boolean previousState = mail.getIsRead();
                    if (previousState == isRead)
                        return;
                    mail.setIsRead(isRead);
                    try {
                        persistency.saveMailbox(mb);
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

    private int calculateMaxEmailId(MailBox mb) {
        int maxId = -1;
        for (Email email : mb.getMails()) {
            if (email == null || email.getId() == null) {
                continue;
            }
            try {
                int currentId = Integer.parseInt(email.getId().trim());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return maxId;
    }

    private String calculateNextEmailId(MailBox mb) {
        int next = calculateMaxEmailId(mb) + 1;
        return next <= 0 ? "1" : String.valueOf(next);
    }

    public String getLastEmailId(String user) {
        String normalizedUser = normalizeEmail(user);
        MailBox mb = findMailBox(normalizedUser);
        if (mb == null)
            return "-1";

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.readLock().lock();
        try {
            return String.valueOf(calculateMaxEmailId(mb));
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

    public List<Email> getUserMails(String userMail, ArrayList<String> listId) {
        String normalizedUser = normalizeEmail(userMail);
        MailBox lookingBox = findMailBox(normalizedUser);
        if (lookingBox == null)
            return null;

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.readLock().lock();
        try {
            return lookingBox.mailPolling(listId);
        } finally {
            boxLock.readLock().unlock();
        }
    }

    public boolean addMailToMailBox(String userMail, String from, String to, String cc, String ccn, String subject, String body, boolean isRead) {
        String normalizedUser = normalizeEmail(userMail);
        MailBox lookingBox = findMailBox(normalizedUser);
        if (lookingBox == null || persistency == null)
            return false;

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            String messageId = calculateNextEmailId(lookingBox);
            lookingBox.addMail(messageId, from, to, cc, ccn, subject, body, isRead);
            try {
                persistency.saveMailbox(lookingBox);
                return true;
            } catch (IOException e) {
                List<Email> mails = lookingBox.getMails();
                if (!mails.isEmpty())
                    mails.removeLast();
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
        if (lookingBox == null || persistency == null || messageId == null)
            return false;

        ReentrantReadWriteLock boxLock = getLockFor(normalizedUser);
        boxLock.writeLock().lock();
        try {
            List<Email> mails = lookingBox.getMails();
            for (int i = 0; i < mails.size(); i++) {
                Email mail = mails.get(i);
                if (mail != null && messageId.equals(mail.getId())) {
                    mails.remove(i);
                    try {
                        persistency.saveMailbox(lookingBox);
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

    public void initializeData(Persistency persistency) {
        if (persistency == null) {
            addLog(ServerOperation.ERROR, "Errore critico: istanza di persistenza nulla");
            return;
        }
        addLog(ServerOperation.INITIALIZATION, "Inizializzazione server - Carico le inbox degli account");
        try {
            this.persistency = persistency;
            loadMailBoxes();
            displayMailBox();
            addLog(ServerOperation.INITIALIZATION, "Mailbox caricate (" + getMailBoxSize() + ") - In attesa di client");
        } catch (IOException e) {
            addLog(ServerOperation.ERROR, "Errore critico inizializzazione persistenza: " + e.getMessage());
        }
    }

    private void displayMailBox() {
        List<MailBox> snapshot;

        snapshot = new ArrayList<>(storedMailBoxes.values());

        Platform.runLater(() -> selectedInboxMails.setAll(snapshot));
    }

    private void loadMailBoxes() throws IOException {
        List<String> accountEmails = persistency.getAllMailName();
        for (String emailAddr : accountEmails) {
            try {
                MailBox mailBox = persistency.getMailbox(emailAddr);
                if (mailBox == null) {
                    continue;
                }
                String normalizedMail = normalizeEmail(mailBox.getMailBoxEmail());
                if (normalizedMail != null && !normalizedMail.isEmpty()) {

                    MailBox existing = storedMailBoxes.putIfAbsent(normalizedMail, mailBox);
                    if (existing != null) {
                        addLog(ServerOperation.ERROR, "Account duplicato rilevato nel file per " + emailAddr + " (indirizzo " + normalizedMail + ") - caricamento ignorato");
                    }

                    //getLockFor(normalizedMail);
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
        DISCONNECTING("op-disc"),
        ERROR("op-error");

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
        if (normalized == null || normalized.isEmpty())
            return null;

        return storedMailBoxes.get(normalized);
    }

    /*
    public boolean registerMailBox(String name, String userMail) {}
    */

    private String normalizeEmail(String email) {
        if (email == null)
            return null;
        return email.trim().toLowerCase();
    }

    private ReentrantReadWriteLock getLockFor(String normalizedEmail) {
        return mailboxLocks.computeIfAbsent(normalizedEmail, k -> new ReentrantReadWriteLock(true));
    }
}