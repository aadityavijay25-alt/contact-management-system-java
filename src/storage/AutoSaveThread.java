package storage;

import java.util.ArrayList;
import model.Contact;

public class AutoSaveThread extends Thread {
    private final ArrayList<Contact> list;
    private final Storable storage;

    public AutoSaveThread(ArrayList<Contact> list, Storable storage) {
        this.list = list;
        this.storage = storage;
        setDaemon(true);          // stops automatically when the app closes
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(30000);          
            } catch (InterruptedException e) {
                return;
            }
            synchronized (list) {             
                storage.save(list);
                System.out.println("Auto-saved " + list.size() + " contacts");
            }
        }
    }
}