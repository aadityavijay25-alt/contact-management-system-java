package storage;

import java.util.ArrayList;
import model.Contact;

public interface Storable {
    void save(ArrayList<Contact> list);
    ArrayList<Contact> load();
}