package ca.accessarchitects.cmpt276group2;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

public class ContactActivity extends AppCompatActivity
{

    private ContactAdapter adapter;
    private TextView emptyText;

    // set up everything necessary to use the recycler view
    // and stuff related to the creation, editing, deletion of contacts.
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_contacts);

        emptyText = findViewById(R.id.emptyText);
        RecyclerView recyclerView = findViewById(R.id.contactsRecyclerView);
        FloatingActionButton addButton = findViewById(R.id.addContactButton);

        adapter = new ContactAdapter(position -> showContactDialog(position));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> showContactDialog(-1));
        updateEmptyState();
    }

    // the contact creation/editing pop-up function
    private void showContactDialog(int position)
    {
        boolean isEdit = position >= 0;
        Contact existing = DataHandler.getInstance().getContact(position);

        View form = LayoutInflater.from(this).inflate(R.layout.add_contact, null);
        TextInputEditText inputName = form.findViewById(R.id.inputName);
        TextInputEditText inputEmail = form.findViewById(R.id.inputEmail);
        TextInputEditText inputPhone = form.findViewById(R.id.inputPhone);

        if (isEdit)
        {
            inputName.setText(existing.getName());
            inputEmail.setText(existing.getEmail());
            inputPhone.setText(existing.getPhoneNumber());
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? R.string.contacts_dialog_edit_title : R.string.contacts_dialog_add_title)
                .setView(form)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null);

        if (isEdit)
        {
            builder.setNeutralButton(R.string.action_delete, (d, which) -> {
                DataHandler.getInstance().removeContact(position);
                adapter.notifyItemRemoved(position);
                updateEmptyState();
            });
        }

        AlertDialog dialog = builder.create();

        // input validation
        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String name = inputName.getText().toString().trim();
                    String email = inputEmail.getText().toString().trim();
                    String phone = inputPhone.getText().toString().trim();

                    if (TextUtils.isEmpty(name)) {
                        inputName.setError(getString(R.string.contacts_error_name_required));
                        return;
                    }
                    if (TextUtils.isEmpty(email) && TextUtils.isEmpty(phone)) {
                        Toast.makeText(this, R.string.contacts_error_email_or_phone,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isEdit) {
                        existing.setName(name);
                        existing.setEmail(email);
                        existing.setPhoneNumber(phone);
                        adapter.notifyItemChanged(position);
                        DataHandler.getInstance().replaceContact(position, existing);
                    } else {
                        int newPosition = DataHandler.getInstance().addContact(new Contact(name, email, phone));
                        adapter.notifyItemInserted(newPosition);
                    }
                    updateEmptyState();
                    dialog.dismiss();
                })
        );

        dialog.show();
    }

    // should we show/hide the 'empty' text?
    private void updateEmptyState()
    {
        emptyText.setVisibility(DataHandler.getInstance().getContactCount() == 0 ? View.VISIBLE : View.GONE);
    }
}