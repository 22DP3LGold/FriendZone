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
import com.friendzone.app.databinding.FragmentRegisterBinding;
import com.friendzone.app.vm.AuthVM;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

/** Reģistrācijas fragments — e-pasts, parole, lietotājvārds un displeja vārds. */
@AndroidEntryPoint
public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthVM                  viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Kopīgs AuthVM ar AuthActivity
        viewModel = new ViewModelProvider(requireActivity()).get(AuthVM.class);

        binding.btnRegister.setOnClickListener(v ->
            viewModel.register(
                binding.etEmail.getText().toString(),
                binding.etPassword.getText().toString(),
                binding.etUsername.getText().toString(),
                binding.etDisplayName.getText().toString()));

        binding.tvGoToLogin.setOnClickListener(v ->
            Navigation.findNavController(view).navigate(R.id.action_register_to_login));

        viewModel.state.observe(getViewLifecycleOwner(), resource -> {
            boolean loading = resource.isLoading();
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnRegister.setEnabled(!loading);
            if (resource.isError() && resource.message != null)
                Snackbar.make(binding.getRoot(), resource.message, Snackbar.LENGTH_LONG).show();
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
