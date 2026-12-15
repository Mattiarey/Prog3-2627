package com.example.server.model;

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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Persistenza {
    private final Path path;

    public Persistenza (String pathBase) throws IOException {
        // non so sinceramente dove sia generato l'eseguibile, quindi non so da dove parta il path per arrivare alla cartella che dovrebbe essere parallela a src
        // String pathBase = "/Data";
        Path p = Path.of(pathBase);

        if(!Files.exists(p)){
            Files.createDirectories(p);
        }
        this.path = p;
    }

    public void saveMailbox(MailBox m) throws IOException, InvalidPathException{
        Path pathFile = getFilePath(m.getMailBoxEmail());

        JSONObject json = m.toJson();

        try(BufferedWriter w = Files.newBufferedWriter(pathFile)){
            json.writeJSONString(w);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public ArrayList<String> getAllMailName () throws IOException{
        try(Stream<Path> s = Files.list(path)){
            return s.filter(Files :: isRegularFile)
                    .map( p -> p.getFileName().toString())
                    .filter( name -> name.endsWith("json"))
                    .collect(Collectors.toCollection(ArrayList::new));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public MailBox getMailbox(String emailAddr) throws NoSuchFileException, RuntimeException, IOException {
        Path pathFile = getFilePath(emailAddr);

        if (Files.exists(pathFile)){
            try (BufferedReader r = Files.newBufferedReader(pathFile)){
                JSONParser parser = new JSONParser();
                JSONObject json = (JSONObject) parser.parse(r);

                return MailBox.fromJson(json);

            }catch (IOException e){
                throw new IOException(e);
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }else {
            NoSuchFileException nsfe = new NoSuchFileException("Questa mailbox non è stata trovata");
            throw nsfe;
        }
    }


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

    private Path getFilePath (String emailAddr){
        String nomeFile = getPlainName(emailAddr);
        return path.resolve(nomeFile + ".json");
    }

    


}
