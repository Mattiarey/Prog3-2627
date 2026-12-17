package com.example.server.network;

import com.example.server.model.DataModel;
import com.example.server.model.Email;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final DataModel dataModel;
    private final JSONParser parser = new JSONParser();

    public ClientHandler(Socket socket, DataModel dataModel) {
        this.socket = socket;
        this.dataModel = dataModel;
    }

    @Override
    public void run() {
        try(Socket activeSocket = this.socket;
             InputStream inStream = activeSocket.getInputStream();
             OutputStream outStream = activeSocket.getOutputStream();
             Scanner in = new Scanner(inStream, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(outStream, true, StandardCharsets.UTF_8)) {

            if(!in.hasNextLine())
                return;

            String line = in.nextLine().trim();
            if(line.isEmpty() || line.equals("\0"))
                return;

            out.println(executeTask(line));
        }
        catch(Exception e) {
            System.err.println("Errore nella gestione del client: " + e.getMessage());
        }
    }

    private String executeTask(String line) {
        try {
            JSONObject req = (JSONObject) parser.parse(line);
            String opCode = (String) req.get("op");

            switch(opCode) {
                case "100": {
                    String mail = ((String) req.get("mail")).trim();
                    if(!dataModel.checkUserMail(mail))
                        return statusResponse("404");
                    dataModel.addLog(DataModel.ServerOperation.LOGIN, "Nuovo login rilevato: " + mail);
                    return statusResponse("100");
                }

                case "200": {
                    String user = ((String) req.get("user")).trim();
                    ArrayList<String>listId = ((ArrayList) req.get("id"));
                    List<Email>mails = dataModel.getUserMails(user, listId);
                    if(mails == null)
                        return statusResponse("404");
                    dataModel.addLog(DataModel.ServerOperation.POLLING, "Richiesta di polling ricevuta da: " + user);
                    return formatEmails(mails);
                }

                case "300": {
                    String from = ((String) req.get("from")).trim();
                    //String to = ((String) req.get("to")).trim();
                    String subject = (String) req.get("subject");
                    String body = (String) req.get("body");
                    //String cc = (String) req.get("cc");
                    //String ccn = (String) req.get("ccn");
                    //String messageId = dataModel.getNextEmailId(to);

                    List<String> toAddresses = readAddresses(req.get("to"));
                    List<String> ccAddresses = readAddresses(req.get("cc"));
                    List<String> ccnAddresses = readAddresses(req.get("ccn"));

                    List<String> addresses = new ArrayList<>();

                    for(List<String> temp : List.of(toAddresses, ccAddresses, ccnAddresses)){
                        for(String temp1 : temp){
                            if(!dataModel.checkUserMail(temp1))
                                return statusResponse("404");
                            addresses.add(temp1);
                        }
                    }

                    String toHeader = String.join(", ", toAddresses);
                    String ccHeader = String.join(", ", ccAddresses);

                    for(String address : addresses){
                        String messageId = dataModel.getNextEmailId(address);

                        if(!dataModel.addMailToMailBox(address, messageId, from, toHeader, ccHeader, "", subject, body, false))
                            return statusResponse("404");
                    }

                    /*if(!dataModel.addMailToMailBox(to, messageId, from, to, cc, "", subject, body, false))
                        return statusResponse("404");
                    dataModel.addLog(DataModel.ServerOperation.ADDING, "Nuova mail ricevuta per l'account: " + to + " - Oggetto: " + subject);
                    if(!cc.isBlank() && !cc.equalsIgnoreCase(to)){
                        boolean ccAdded = dataModel.addMailToMailBox(cc, messageId, from, to, cc, "", subject, body, false);
                        if (!ccAdded)
                            return statusResponse("404");
                    }
                    if(!ccn.isBlank() && !ccn.equalsIgnoreCase(to)){
                        boolean ccnAdded = dataModel.addMailToMailBox(ccn, messageId, from, to, cc, "", subject, body, false);
                        if (!ccnAdded)
                            return statusResponse("404");
                    }*/
                    return statusResponse("300");
                }

                case "400": {
                    String deleteMessageId = ((String) req.get("deleteMessageId")).trim();
                    String deleteFrom = ((String) req.get("deleteFrom")).trim();
                    if(!dataModel.deleteMailFromMailBox(deleteFrom, deleteMessageId))
                        return statusResponse("404");
                    dataModel.addLog(DataModel.ServerOperation.DELETING, "Mail eliminata dall'account: " + deleteFrom + " - Oggetto: " + deleteMessageId);
                    return statusResponse("400");
                }

                case "500": {
                    String user = ((String) req.get("user")).trim();
                    dataModel.addLog(DataModel.ServerOperation.DISCONNECTING, "User " + user + " disconnecting from the server");
                    return statusResponse("500");
                }

                case "600": {
                    String user = ((String) req.get("user")).trim();
                    String mailId = ((String) req.get("id")).trim();
                    dataModel.setIsRead(mailId, user, true);
                    return statusResponse("600");
                }

                default:
                    return statusResponse("404");
            }
        }
        catch(Exception e) {
            e.printStackTrace();
            return statusResponse("404");
        }
    }

    private String formatEmails(List<Email>mails) {
        JSONObject res = new JSONObject();
        res.put("status", "200");

        JSONArray mailArray = new JSONArray();
        for(Email mail : mails) {
            JSONObject item = new JSONObject();
            item.put("id", mail.getId());
            item.put("from", mail.getFrom());
            item.put("to", mail.getTo());
            item.put("cc", mail.getCC());
            item.put("subject", mail.getSubject());
            item.put("body", mail.getBody());
            item.put("isRead", mail.getIsRead());
            mailArray.add(item);
        }

        res.put("mails", mailArray);
        return res.toJSONString();
    }

    private String statusResponse(String status) {
        JSONObject res = new JSONObject();
        res.put("status", status);
        return res.toJSONString();
    }

    private List<String> readAddresses(Object value) {
        if(!(value instanceof JSONArray array))
            return null;

        List<String> addresses = new ArrayList<>();

        for(Object item : array) {
            if(!(item instanceof String address) || address.isBlank())
                return null;

            String trimmed = address.trim();
            boolean alreadyPresent = addresses.stream().anyMatch(existing -> existing.equalsIgnoreCase(trimmed));

            if(!alreadyPresent)
                addresses.add(trimmed);
        }

        return addresses;
    }
}