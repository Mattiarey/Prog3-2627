package com.example.server.model;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Persistenza {
    private static final String JSON_EXTENSION = ".json";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

    private final Path path;

    public Persistenza (String pathBase) throws IOException {
        // non so sinceramente dove sia generato l'eseguibile, quindi non so da dove parta il path per arrivare alla cartella che dovrebbe essere parallela a src
        // String pathBase = "Data";
        Path p = Path.of(pathBase);

        if(!Files.exists(p)){
            Files.createDirectories(p);
        }
        this.path = p;
    }

    public void saveMailbox(MailBox m) throws IOException{
        Path pathFile = getFilePath(m.getMailBoxEmail());
        JSONObject json = mailboxToJson(m);

        try (BufferedWriter writer = Files.newBufferedWriter(pathFile)) {
            json.writeJSONString(writer);
        }
    }
    public List<String> getAllMailName() throws IOException {
        try (Stream<Path> stream = Files.list(path)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> name.endsWith(JSON_EXTENSION))
                    .map(name -> name.substring(0, name.length() - JSON_EXTENSION.length()))
                    .map(this::decodeEmailFromFileName)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
    }
    public MailBox getMailbox(String emailAddr) throws IOException, ParseException {
        Path pathFile = getFilePath(emailAddr);

        if (Files.notExists(pathFile)) {
            throw new NoSuchFileException("Mailbox non trovata per l'indirizzo: " + emailAddr);
        }

        try (BufferedReader reader = Files.newBufferedReader(pathFile)) {
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(reader);
            return mailboxFromJson(json);
        }
    }


    private Path getFilePath(String emailAddr) {
        if (emailAddr == null || !EMAIL_PATTERN.matcher(emailAddr.trim()).matches()) {
            throw new IllegalArgumentException("Indirizzo email non valido per il salvataggio: " + emailAddr);
        }
        String normalizedEmail = emailAddr.trim().toLowerCase();
        String encodedFileName = encodeEmailForFileName(normalizedEmail) + JSON_EXTENSION;
        return path.resolve(encodedFileName);
    }

    private String encodeEmailForFileName(String normalizedEmail) {
        return normalizedEmail.replace("@", "_at_");
    }

    private String decodeEmailFromFileName(String plainFileName) {
        return plainFileName.replace("_at_", "@");
    }

    @SuppressWarnings("unchecked")
    private JSONObject mailboxToJson(MailBox mailBox) {
        JSONObject json = new JSONObject();
        json.put("mailBoxName", mailBox.getMailBoxName());
        json.put("mailBoxEmail", mailBox.getMailBoxEmail());

        JSONArray emailsArray = new JSONArray();
        for (Email email : mailBox.getMails()) {
            emailsArray.add(emailToJson(email));
        }
        json.put("emails", emailsArray);

        return json;
    }

    private MailBox mailboxFromJson(JSONObject json) {
        String name = (String) json.get("mailBoxName");
        String address = (String) json.get("mailBoxEmail");

        MailBox mailBox = new MailBox(name, address);

        JSONArray emailsArray = (JSONArray) json.get("emails");
        if (emailsArray != null) {
            for (Object item : emailsArray) {
                JSONObject emailJson = (JSONObject) item;
                addEmailFromJson(mailBox, emailJson);
            }
        }

        return mailBox;
    }

    @SuppressWarnings("unchecked")
    private JSONObject emailToJson(Email email) {
        JSONObject json = new JSONObject();
        json.put("messageId", email.getId());
        json.put("from", email.getFrom());
        json.put("to", email.getTo());
        json.put("cc", email.getCC());
        json.put("subject", email.getSubject());
        json.put("body", email.getBody());
        json.put("isRead", email.getIsRead());
        return json;
    }

    private void addEmailFromJson(MailBox mailBox, JSONObject json) {
        String messageId = (String) json.get("messageId");
        String from = (String) json.get("from");
        String to = (String) json.get("to");
        String cc = (String) json.get("cc");
        String subject = (String) json.get("subject");
        String body = (String) json.get("body");
        boolean isRead = Boolean.TRUE.equals(json.get("isRead"));

        mailBox.addMail(messageId, from, to, cc, subject, body, isRead);
    }

}
