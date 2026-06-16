package com.friendzone.app.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.friendzone.app.R;
import com.friendzone.app.databinding.ActivityAuthBinding;
import com.friendzone.app.vm.AuthVM;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

/** Autentifikācijas aktivitāte — mitina LoginFragment un RegisterFragment, apstrādā Google pierakstīšanos. */
@AndroidEntryPoint
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;
    private AuthVM              viewModel;
    private GoogleSignInClient  googleSignInClient;

    // Google pierakstīšanās startētājs — apstrādā Google konta izvēles rezultātu
    private final ActivityResultLauncher<Intent> googleLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            try {
                GoogleSignInAccount account =
                    GoogleSignIn.getSignedInAccountFromIntent(result.getData()).getResult();
                viewModel.googleSignIn(account);
            } catch (Exception e) {
                showSnackbar("Google pierakstīšanās atcelta");
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding   = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(AuthVM.class);

        // Konfigurē Google pierakstīšanos ar ID tokena pieprasīšanu
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Novēro autentifikācijas stāvokli — uz MainActivity vai kļūdas paziņojums
        viewModel.state.observe(this, resource -> {
            if (resource.isSuccess()) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else if (resource.isError()) {
                showSnackbar(resource.message);
            }
        });
    }

    /** Izsauc LoginFragment, kad lietotājs nospiež Google pierakstīšanās pogu. */
    public void launchGoogleSignIn() {
        googleLauncher.launch(googleSignInClient.getSignInIntent());
    }

    private void showSnackbar(String message) {
        Snackbar.make(binding.getRoot(),
                message != null ? message : "Kļūda",
                Snackbar.LENGTH_LONG).show();
    }
}
