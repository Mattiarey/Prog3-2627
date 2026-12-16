package com.example.server.model;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Persistency {
    private static final String JSON_EXTENSION = ".json";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private final Path path;

    public Persistency(String pathBase) throws IOException {
        Path p = Path.of(pathBase).toAbsolutePath().normalize();
        if(!Files.exists(p))
            Files.createDirectories(p);
        this.path = p;
    }

    public void saveMailbox(MailBox m) throws IOException {
        Path pathFile = getFilePath(m.getMailBoxEmail());
        JSONObject json = mailboxToJson(m);

        try(BufferedWriter writer = Files.newBufferedWriter(pathFile)) {
            writer.write(json.toJSONString());
        }
    }

    public List<String> getAllMailName() throws IOException {
        try(Stream<Path> stream = Files.list(path)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> name.endsWith(JSON_EXTENSION))
                    .map(name -> name.substring(0, name.length() - JSON_EXTENSION.length()))
                    .map(name -> name.trim().toLowerCase())
                    .toList();
        }
    }
    public MailBox getMailbox(String emailAddr) throws IOException, ParseException {
        Path pathFile = getFilePath(emailAddr);

        if(Files.notExists(pathFile))
            throw new NoSuchFileException("Mailbox non trovata per l'indirizzo: " + emailAddr);

        try(BufferedReader reader = Files.newBufferedReader(pathFile)) {
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(reader);
            return mailboxFromJson(json);
        }
    }

    private Path getFilePath(String emailAddr) {
        if(emailAddr == null || !EMAIL_PATTERN.matcher(emailAddr.trim()).matches())
            throw new IllegalArgumentException("Indirizzo email non valido per il salvataggio: " + emailAddr);
        String normalizedEmail = emailAddr.trim().toLowerCase();
        String encodedFileName = normalizedEmail + JSON_EXTENSION;
        return path.resolve(encodedFileName);
    }

    @SuppressWarnings("unchecked")
    private JSONObject mailboxToJson(MailBox mailBox) {
        JSONObject json = new JSONObject();
        json.put("MailBoxName", mailBox.getMailBoxName());
        json.put("MailBoxMail", mailBox.getMailBoxEmail());

        JSONArray emailsArray = new JSONArray();
        for(Email email : mailBox.getMails()) {
            emailsArray.add(emailToJson(email));
        }
        json.put("Inbox", emailsArray);

        return json;
    }

    @SuppressWarnings("unchecked")
    private JSONObject emailToJson(Email email) {
        JSONObject json = new JSONObject();
        json.put("MessageId", email.getId());
        json.put("From", email.getFrom());
        json.put("To", email.getTo());
        json.put("CC", email.getCC());
        json.put("Subject", email.getSubject());
        json.put("Body", email.getBody());
        json.put("IsRead", email.getIsRead());
        return json;
    }

    private MailBox mailboxFromJson(JSONObject json) {
        String name = (String) json.get("MailBoxName");
        String address = (String) json.get("MailBoxMail");

        MailBox mailBox = new MailBox(name, address);

        JSONArray emailsArray = (JSONArray) json.get("Inbox");
        if(emailsArray != null) {
            for(Object item : emailsArray) {
                JSONObject emailJson = (JSONObject) item;
                addEmailFromJson(mailBox, emailJson);
            }
        }

        return mailBox;
    }

    private void addEmailFromJson(MailBox mailBox, JSONObject json) {
        String messageId = String.valueOf(json.get("MessageId"));
        String from = (String) json.get("From");
        String to = extractAddresses(json.get("To"));
        String cc = extractAddresses(json.get("CC"));
        String ccn = extractAddresses(json.get("CCn"));
        String subject = (String) json.get("Subject");
        String body = (String) json.get("Body");
        boolean isRead = Boolean.TRUE.equals(json.get("IsRead"));

        mailBox.addMail(messageId, from, to, cc, ccn, subject, body, isRead);
    }

    private String extractAddresses(Object value) {
        if(value == null)
            return "";
        if(value instanceof JSONArray array) {
            List<String> values = new ArrayList<>();
            for(Object element : array) {
                if(element != null) {
                    String str = element.toString().trim();
                    if(!str.isEmpty())
                        values.add(str);
                }
            }
            return String.join(", ", values);
        }
        return value.toString().trim();
    }
}
