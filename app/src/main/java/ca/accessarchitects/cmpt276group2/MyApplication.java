package ca.accessarchitects.cmpt276group2;

import android.app.Application;

import androidx.room3.Room;

public class MyApplication extends Application {
    MyDatabase myDatabase;

    @Override
    public void onCreate()
    {
        super.onCreate();
        myDatabase = Room.databaseBuilder(this, MyDatabase.class, MyDatabase.NAME).fallbackToDestructiveMigration().build();
    }

    public MyDatabase getMyDatabase()
    {
        return myDatabase;
    }
}
