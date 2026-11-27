package storage;

import java.io.*;
import java.util.ArrayList;
import model.Contact;

public class FileStorage implements Storable {
    private static final String FILE = "contacts.dat";

    @Override
    public synchronized void save(ArrayList<Contact> list) {
        try (ObjectOutputStream out =
                 new ObjectOutputStream(new FileOutputStream(FILE))) {
            out.writeObject(list);                  
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public synchronized ArrayList<Contact> load() {
        File f = new File(FILE);
        if (!f.exists()) {
            return new ArrayList<>();               
        }
        try (ObjectInputStream in =
                 new ObjectInputStream(new FileInputStream(f))) {
            return (ArrayList<Contact>) in.readObject();   
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Load failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}