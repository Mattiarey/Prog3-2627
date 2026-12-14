package com.example.server.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Persistenza {
    private final Path path;

    public Persistenza () throws IOException {
        // non so sinceramente dove sia generato l'eseguibile, quindi non so da dove parta il path per arrivare alla cartella che dovrebbe essere parallela a src
        String pathBase = "/Data";
        Path p = Path.of(pathBase);

        if(!Files.exists(p)){
            Files.createDirectories(p);
        }
        this.path = p;
    }


//    public void saveMailbox(MailBox m) throws IOException{
//
//    }
//    public ArrayList<String> getAllMailName () {
//
//    }
//    public MailBox getMailName(String plainName) {
//
//    }


    // in questo modo si evitano mail strane che rompono il file system
    private String getPlainName(String mail){
        String regex = "^([a-zA-Z0-9]+)@([a-zA-Z0-9]+)\\\\.([a-zA-Z0-9]+)$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(mail);

        if (matcher.matches()) {
            String prima = matcher.group(1);    // "mario"
            String dopo = matcher.group(2);     // "gmail"
            String dopodopo = matcher.group(3); // "it"

            return prima.toUpperCase() + "_" + dopo.toUpperCase() + "_" + dopodopo.toUpperCase();
        } return "";
    }
    


}
