package com.example.safenow;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Imports Firebase
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText etNom, etEmail, etPassword;
    Button btnRegister;

    // Instances Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore dbFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register2);

        // Initialisation Firebase
        mAuth = FirebaseAuth.getInstance();
        dbFirestore = FirebaseFirestore.getInstance();

        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nom = etNom.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();

                if (nom.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                } else if (pass.length() < 6) {
                    Toast.makeText(RegisterActivity.this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
                } else {
                    registerWithFirebase(nom, email, pass);
                }
            }
        });
    }

    private void registerWithFirebase(String nom, String email, String pass) {
        // 1. Création de l'utilisateur dans Firebase Auth (Sécurité)
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // 2. Si l'auth réussit, on enregistre les infos dans Firestore (Base de données)
                        // On passe aussi 'pass' ici pour correspondre à la structure d'Aya
                        saveUserToFirestore(nom, email, pass);
                    } else {
                        Toast.makeText(RegisterActivity.this, "Erreur : " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToFirestore(String nom, String email, String pass) {
        // Création de l'objet avec les mêmes clés que la capture d'Aya
        Map<String, Object> user = new HashMap<>();
        user.put("nom", nom);
        user.put("email", email);
        user.put("motDePasse", pass);

        // Utilisation de l'email comme nom de document pour être identique à Aya
        dbFirestore.collection("users").document(email)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(RegisterActivity.this, "Inscription réussie !", Toast.LENGTH_SHORT).show();
                    finish(); // Retour au Login
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(RegisterActivity.this, "Erreur Firestore : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}