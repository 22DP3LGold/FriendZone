package com.friendzone.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.friendzone.app.R;
import com.friendzone.app.activities.AuthActivity;
import com.friendzone.app.databinding.FragmentLoginBinding;
import com.friendzone.app.vm.AuthVM;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthVM               viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Share AuthVM with the hosting AuthActivity so Google sign-in result flows correctly
        viewModel = new ViewModelProvider(requireActivity()).get(AuthVM.class);

        binding.btnSignIn.setOnClickListener(v ->
            viewModel.login(
                binding.etEmail.getText().toString(),
                binding.etPassword.getText().toString()));

        binding.btnGoogleSignIn.setOnClickListener(v ->
            ((AuthActivity) requireActivity()).launchGoogleSignIn());

        binding.tvGoToRegister.setOnClickListener(v ->
            Navigation.findNavController(view).navigate(R.id.action_login_to_register));

        binding.tvForgotPassword.setOnClickListener(v -> {
            viewModel.resetPassword(binding.etEmail.getText().toString());
            Snackbar.make(binding.getRoot(), "Reset email sent!", Snackbar.LENGTH_SHORT).show();
        });

        viewModel.state.observe(getViewLifecycleOwner(), resource -> {
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSignIn.setEnabled(!loading);
            if (resource.isError() && resource.message != null)
                Snackbar.make(binding.getRoot(), resource.message, Snackbar.LENGTH_LONG).show();
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
