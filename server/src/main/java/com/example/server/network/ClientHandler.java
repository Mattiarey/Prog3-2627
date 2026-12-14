package com.example.server.network;

import com.example.server.model.DataModel;
import com.example.server.model.Email;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final DataModel dataModel;

    private static final Pattern REQUEST_PATTERN = Pattern.compile("^(100|200|300|400|500)\\|(.*)$");
    private static final Pattern POLLING_PATTERN = Pattern.compile("^([^|]+)\\|([^|]*)$");
    private static final Pattern LOGIN_LOGOUT_PATTERN = Pattern.compile("^([^|]+)$");
    private static final Pattern SEND_MAIL_PATTERN = Pattern.compile("^([^|]+)\\|([^|]+)\\|([^|]+)\\|([^|]*)\\|([^|]*)\\|([^|]*)\\|(true|false)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DELETE_MAIL_PATTERN = Pattern.compile("^([^|]+)\\|([^|]+)$");

    public ClientHandler(Socket socket, DataModel dataModel) {
        this.socket = socket;
        this.dataModel = dataModel;
    }

    // Login == 100
    // Polling == 200
    // Invio di mail (salvataggio nella mailBox del destinatario) == 300
    // Cancellazione di mail (cancellazione dalla mailBox del mittente) == 400
    // Logout == 500

    @Override
    public void run() {
        try(InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            while(in.hasNextLine()) {
                String rawLine = in.nextLine();
                if(rawLine == null)
                    continue;

                String line = rawLine.trim();
                if(line.isEmpty() || line.equals("\0"))
                    continue;

                out.println(executeTask(line));
            }
        }
        catch (Exception e) {
            System.err.println("Errore nella gestione del client: " + e.getMessage());
        }
    }

    private String executeTask(String line) {
        Matcher reqMatcher = REQUEST_PATTERN.matcher(line);
        if(!reqMatcher.matches())
            return "404";

        String opCode = reqMatcher.group(1);
        String payload = reqMatcher.group(2);

        switch(opCode) {
            case "100": {
                Matcher m = LOGIN_LOGOUT_PATTERN.matcher(payload.trim());
                if(!m.matches())
                    return "404";
                String mail = m.group(1).trim();
                if(dataModel.checkUserMail(mail)) {
                    dataModel.addLog(DataModel.ServerOperation.LOGIN, "Nuovo login rilevato: " + mail);
                    return "100";
                }
                return "404";
            }
            case "200": {
                Matcher m = POLLING_PATTERN.matcher(payload.trim());
                if(!m.matches())
                    return "404";
                String user = m.group(1).trim();
                String id = m.group(2).trim();
                List<Email>mails = dataModel.getUserMails(user, id);
                if(mails == null)
                    return "404";
                dataModel.addLog(DataModel.ServerOperation.POLLING, "Richiesta di polling ricevuta da: " + user);
                return formatEmails(mails);
            }

            case "300": { // Invio email: 300|messageId|from|to|subject|body|isRead
                Matcher m = SEND_MAIL_PATTERN.matcher(payload);
                if(!m.matches())
                    return "404";
                String messageId = m.group(1).trim();
                String from = m.group(2).trim();
                String to = m.group(3).trim();
                String cc = m.group(4).trim();
                String subject = m.group(5);
                String body = m.group(6);
                boolean isRead = Boolean.parseBoolean(m.group(7).trim());

                boolean added = dataModel.addMailToMailBox(to, messageId, from, to, cc, subject, body, isRead);
                if(!added)
                    return "404";
                if(!cc.isBlank() && !cc.equalsIgnoreCase(to)){
                    boolean ccAdded = dataModel.addMailToMailBox(cc, messageId, from, to, cc, subject, body, isRead);
                    if (!ccAdded)
                        return "404";
                }
                dataModel.addLog(DataModel.ServerOperation.ADDING, "Nuova mail ricevuta per l'account: " + to + " - Oggetto: " + subject);
                return "300";
            }

            case "400": { // Cancellazione email: 400|deleteMessageId|deleteFrom
                Matcher m = DELETE_MAIL_PATTERN.matcher(payload);
                if(!m.matches())
                    return "404";
                String deleteMessageId = m.group(1).trim();
                String deleteFrom = m.group(2).trim();

                boolean deleted = dataModel.deleteMailFromMailBox(deleteFrom, deleteMessageId);
                if(!deleted)
                    return "404";
                dataModel.addLog(DataModel.ServerOperation.DELETING, "Mail eliminata dall'account: " + deleteFrom + " - Oggetto: " + deleteMessageId);
                return "400";
            }

            case "500": { // Logout: 500|user
                Matcher m = LOGIN_LOGOUT_PATTERN.matcher(payload.trim());
                if(!m.matches())
                    return "404";
                String user = m.group(1).trim();
                dataModel.addLog(DataModel.ServerOperation.DISCONNECTING, "User " + user + " disconnecting from the server");
                return "500";
            }

            //CASE DELL'ID DELLA MAIL LETTA
                //dataModel.setIsRead(id, user, true)

            default:
                return "404";
        }
    }

    private String formatEmails(List<Email>mails) {
        if(mails.isEmpty())
            return "200";

        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < mails.size(); i++) {
            Email mail = mails.get(i);
            if(i > 0)
                sb.append(";");
            sb.append(String.join("|",
                    mail.getId(),
                    mail.getFrom(),
                    mail.getTo(),
                    mail.getCC() == null ? "" : mail.getCC(),
                    mail.getSubject(),
                    mail.getBody(),
                    String.valueOf(mail.getIsRead())
            ));
        }
        return sb.toString();
    }
}