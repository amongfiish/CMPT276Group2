package ca.accessarchitects.cmpt276group2;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Main activity of the app
public class MainActivity extends AppCompatActivity
{

    private FirebaseAuth mAuth;

    // the list of medications with Taken buttons
    private TakeMedicationAdapter dueAdapter;
    private TextView emptyMedsText;

    // Initializes the UI layout, notification channels, the list of due medications,
    // and listeners for the nav bar
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        NotificationHelper.createNotificationChannel(this);
        checkNotificationPermission();

        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ((Button)findViewById(R.id.buttonNewMedication)).setOnClickListener(v -> {
            // new medication view (Lucas)
            Intent intent = new Intent(MainActivity.this, MedicationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        ((Button)findViewById(R.id.buttonNewContact)).setOnClickListener(v -> {
            // new contact view (Aneesh)
            Intent intent = new Intent(MainActivity.this, ContactActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        // medication list with Taken buttons
        emptyMedsText = findViewById(R.id.emptyMedsText);
        RecyclerView dueList = findViewById(R.id.ScrollView);
        dueAdapter = new TakeMedicationAdapter();
        dueList.setLayoutManager(new LinearLayoutManager(this));
        dueList.setAdapter(dueAdapter);
    }

    // Checks if a user is signed in or not when first opening the app
    @Override
    public void onStart()
    {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null)
        {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        }
    }

    // Refresh whenever we come back, e.g. after adding a medication
    @Override
    protected void onResume()
    {
        super.onResume();
        dueAdapter.notifyDataSetChanged();

        boolean hasMedications = DataHandler.getInstance().getMedicationCount() > 0;
        emptyMedsText.setVisibility(hasMedications ? View.GONE : View.VISIBLE);
    }

    // Requests for notification permissions
    private void checkNotificationPermission()
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED)
            {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}