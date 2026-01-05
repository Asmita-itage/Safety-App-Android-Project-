package com.example.safetyapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ContactsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    ListView lvContacts;
    ArrayList<String> contactList;
    ArrayAdapter<String> adapter;
    ArrayList<Integer> contactIds; // store IDs for update/delete

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        dbHelper = new DatabaseHelper(this);
        lvContacts = findViewById(R.id.lvContacts);
        Button btnAddContact = findViewById(R.id.btnAddContact);

        contactList = new ArrayList<>();
        contactIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, contactList);
        lvContacts.setAdapter(adapter);

        loadContacts();

        // Add contact button
        btnAddContact.setOnClickListener(v -> showAddContactDialog());
        Button btnExportDB = findViewById(R.id.btnExportDB);
        btnExportDB.setOnClickListener(v -> dbHelper.exportDatabase(this));


        // On item click - Edit/Delete
        lvContacts.setOnItemClickListener((parent, view, position, id) -> {
            int contactId = contactIds.get(position);
            String currentData = contactList.get(position);
            showEditDeleteDialog(contactId, currentData);
        });
    }

    // Load all contacts from DB
    private void loadContacts() {
        contactList.clear();
        contactIds.clear();
        Cursor cursor = dbHelper.getAllContacts();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String number = cursor.getString(cursor.getColumnIndexOrThrow("number"));
                contactList.add(name + " - " + number);
                contactIds.add(id);
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    // Add new contact
    private void showAddContactDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Contact");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_contact, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etNumber = view.findViewById(R.id.etNumber);

        builder.setView(view);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String number = etNumber.getText().toString().trim();
            if (!name.isEmpty() && !number.isEmpty()) {
                boolean inserted = dbHelper.insertContact(name, number);
                if (inserted) {
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show();
                    loadContacts();
                } else {
                    Toast.makeText(this, "Failed to add contact", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // Edit/Delete contact dialog
    private void showEditDeleteDialog(int contactId, String currentData) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Action");
        builder.setMessage(currentData);

        builder.setPositiveButton("Edit", (dialog, which) -> showEditContactDialog(contactId));
        builder.setNegativeButton("Delete", (dialog, which) -> {
            boolean deleted = dbHelper.deleteContact(contactId);
            if (deleted) {
                Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show();
                loadContacts();
            } else {
                Toast.makeText(this, "Failed to delete contact", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }

    // Edit contact dialog
    private void showEditContactDialog(int contactId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Contact");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_contact, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etNumber = view.findViewById(R.id.etNumber);

        // Pre-fill current data
        Cursor cursor = dbHelper.getAllContacts();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                if (id == contactId) {
                    etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                    etNumber.setText(cursor.getString(cursor.getColumnIndexOrThrow("number")));
                    break;
                }
            }
            cursor.close();
        }

        builder.setView(view);
        builder.setPositiveButton("Update", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String number = etNumber.getText().toString().trim();
            if (!name.isEmpty() && !number.isEmpty()) {
                boolean updated = dbHelper.updateContact(contactId, name, number);
                if (updated) {
                    Toast.makeText(this, "Contact updated", Toast.LENGTH_SHORT).show();
                    loadContacts();
                } else {
                    Toast.makeText(this, "Failed to update contact", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

}
