package ca.accessarchitects.cmpt276group2;

import java.util.Vector;

// tracks information about the user's contacts and medications in a singleton
// so that it can be accessed anywhere it is needed
public class DataHandler
{
    public Vector<Contact> contacts;
    public Vector<Medication> medications;

    private MyDatabase database;
    private boolean changedMedications;
    private boolean changedContacts;

    private static DataHandler singleton = null;

    public static DataHandler getInstance()
    {
        if (singleton == null)
        {
            singleton = new DataHandler();
        }

        return singleton;
    }

    public void setDatabase(MyDatabase database)
    {
        this.database = database;
        loadSql();
    }

    public void loadSql()
    {
        if (database == null)
        {
            return;
        }

        MedicationDao medicationDao = database.medicationDao();
        medications = new Vector<>(medicationDao.getAll());

        ContactDao contactDao = database.contactDao();
        contacts = new Vector<>(contactDao.getAll());
    }

    public void saveSql()
    {
        if (database == null)
        {
            return;
        }

        if (changedMedications)
        {
            changedMedications = false;
            MedicationDao medicationDao = database.medicationDao();
            for (Medication medication : medications)
            {
                medicationDao.insertMedication(medication);
            }
        }

        if (changedContacts)
        {
            changedContacts = false;
            ContactDao contactDao = database.contactDao();
            for (Contact contact : contacts)
            {
                contactDao.insertContact(contact);
            }
        }
    }

    public Contact getContact(int index)
    {
        if (index < 0 || index > contacts.size())
        {
            return null;
        }

        return contacts.elementAt(index);
    }

    public Medication getMedication(int index)
    {
        if (index < 0 || index > medications.size())
        {
            return null;
        }

        return medications.elementAt(index);
    }

    public int getContactCount()
    {
        return contacts.size();
    }

    public int getMedicationCount()
    {
        return medications.size();
    }

    public int addContact(Contact contact)
    {
        changedContacts = true;
        contacts.add(contact);
        saveSql();
        return contacts.size() - 1;
    }

    public int addMedication(Medication medication)
    {
        changedMedications = true;
        medications.add(medication);
        saveSql();
        return medications.size() - 1;
    }

    public boolean removeContact(int index)
    {
        if (contacts.elementAt(index) == null)
        {
            return false;
        }

        ContactDao contactDao = database.contactDao();
        contactDao.deleteContact(contacts.elementAt(index));

        contacts.removeElementAt(index);

        return true;
    }

    public boolean removeMedication(int index)
    {
        if (medications.elementAt(index) == null)
        {
            return false;
        }

        MedicationDao medicationDao = database.medicationDao();
        medicationDao.deleteMedication(medications.elementAt(index));

        medications.removeElementAt(index);

        return true;
    }

    public void replaceMedication(int index, Medication medication)
    {
        if (medications.elementAt(index) == null)
        {
            return;
        }

        medications.set(index, medication);
        changedMedications = true;
        saveSql();
    }

    public void replaceContact(int index, Contact contact)
    {
        if (contacts.elementAt(index) == null)
        {
            return;
        }

        contacts.set(index, contact);
        changedContacts = true;
        saveSql();
    }

    private DataHandler()
    {
        contacts = new Vector<>();
        medications = new Vector<>();
    }
}
