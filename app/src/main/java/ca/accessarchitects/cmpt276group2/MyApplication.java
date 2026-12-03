package ca.accessarchitects.cmpt276group2;

import android.app.Application;

import androidx.room3.Room;

// the application class that primarily tracks the global state of the database.
public class MyApplication extends Application {
    MyDatabase myDatabase;

    @Override
    public void onCreate()
    {
        super.onCreate();
        // maybe a controversial choice to allow on main thread but for the purposes of our demo application it shouldn't cause problems
        myDatabase = Room.databaseBuilder(this, MyDatabase.class, MyDatabase.NAME).fallbackToDestructiveMigration().allowMainThreadQueries().build();
        DataHandler.getInstance().setDatabase(myDatabase);
        DataHandler.getInstance().loadSql();
    }

    public MyDatabase getMyDatabase()
    {
        return myDatabase;
    }
}
