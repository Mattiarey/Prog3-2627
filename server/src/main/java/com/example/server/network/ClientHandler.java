package com.example.server.network;

import com.example.server.model.DataModel;
import com.example.server.model.Email;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final DataModel dataModel;

    public ClientHandler(Socket socket, DataModel dataModel) {
        this.socket = socket;
        this.dataModel = dataModel;
    }

    //Login == 100
    //Polling == 200
    //Invio di mail (salvataggio nella mailBox del destinatario) == 300
    //Cancellazione di mail (cancellazione dalla mailBox del mittente) == 400
    //Logout == 500

    @Override
    public void run() {
        try( InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream);
             PrintWriter out = new PrintWriter(outStream, true)) {
            while(in.hasNextLine()) {
                String codeLine = in.nextLine().trim();

                if(codeLine.isEmpty() || codeLine.equals("\0"))
                    continue;

                out.println(executeTask(codeLine, in));
            }
        } catch (Exception e) {
            System.err.println("Errore nella gestione del client: " + e.getMessage());
        }
    }

    private String executeTask(String codeLine, Scanner in) {
        String user;
        switch(codeLine) {
            case "100": //Login
                String mail = in.nextLine().trim();
                if(dataModel.checkUserMail(mail)) {
                    dataModel.addLog(DataModel.ServerOperation.LOGIN, "Nuovo login rilevato: " + mail);
                    return "100";
                } else
                    return "404";

            case "200": //Polling
                user = in.nextLine().trim();
                List<Email>mails = dataModel.getUserMails(user);
                if(mails == null)
                    return "404";
                dataModel.addLog(DataModel.ServerOperation.POLLING, "Richiesta di polling ricevuta da: " + user);
                return formatEmails(mails);

            case "300": //Invio email
                String messageId = in.nextLine();
                String from = in.nextLine();
                String to = in.nextLine();
                String subject = in.nextLine();
                String body = in.nextLine();
                boolean isRead = Boolean.parseBoolean(in.nextLine().trim());
                boolean added = dataModel.addMailToMailBox(to, messageId, from, to, subject, body, isRead);
                if(!added)
                    return "404";
                dataModel.addLog(DataModel.ServerOperation.ADDING, "Nuova mail ricevuta per l'account: " + to + " - Oggetto: " + subject);
                return "200";

            case "400": //Cancellazione email
                String deleteMessageId = in.nextLine();
                String deleteFrom = in.nextLine();
                boolean deleted = dataModel.deleteMailFromMailBox(deleteFrom, deleteMessageId);
                if(!deleted)
                    return "404";
                dataModel.addLog(DataModel.ServerOperation.DELETING, "Mail eliminata dall'account: " + deleteFrom + " - Oggetto: " + deleteMessageId);
                return "300";

            case "500":
                user = in.nextLine().trim();
                dataModel.resetMailBox(user);
                dataModel.addLog(DataModel.ServerOperation.DISCONNECTING, "User " + user + " disconnecting from the server");
                return "400";

            default:
                return "404";
        }
    }

    private String formatEmails(List<Email>mails) {
        if(mails.isEmpty())
            return "";

        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < mails.size(); i++) {
            Email mail = mails.get(i);
            if(i > 0)
                sb.append(";");
            sb.append(String.join("|",
                    mail.getId(),
                    mail.getFrom(),
                    mail.getTo(),
                    mail.getSubject(),
                    mail.getBody(),
                    String.valueOf(mail.getIsRead())
            ));
        }
        return sb.toString();
    }
}
