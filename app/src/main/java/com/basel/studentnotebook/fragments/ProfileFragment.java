package com.basel.studentnotebook.fragments;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.basel.studentnotebook.R;
import com.basel.studentnotebook.activities.LoginActivity;

public class ProfileFragment extends Fragment {

    TextView tvName, tvMajor, tvSessions;
    SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);
        tvName = root.findViewById(R.id.tvProfileName);
        tvMajor = root.findViewById(R.id.tvProfileMajor);
        tvSessions = root.findViewById(R.id.tvProfileSessions);
        sharedPreferences = requireContext().getSharedPreferences("user", Context.MODE_PRIVATE);

        root.findViewById(R.id.btnEditProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog();
            }
        });
        root.findViewById(R.id.btnLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
        showProfile();
        return root;
    }

    private void showProfile() {
        tvName.setText(sharedPreferences.getString("username", ""));
        tvMajor.setText(sharedPreferences.getString("major", ""));
        tvSessions.setText(getString(R.string.sessions_value, sharedPreferences.getInt("sessions", 0)));
    }

    private void showEditDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_edit_profile);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        EditText etName = dialog.findViewById(R.id.etProfileName);
        EditText etMajor = dialog.findViewById(R.id.etProfileMajor);
        Button btnSave = dialog.findViewById(R.id.btnSaveProfile);
        etName.setText(sharedPreferences.getString("username", ""));
        etMajor.setText(sharedPreferences.getString("major", ""));
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String major = etMajor.getText().toString().trim();
                if (name.equals("") || major.equals("")) {
                    Toast.makeText(getContext(), R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
                    return;
                }
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("username", name);
                editor.putString("major", major);
                editor.apply();
                dialog.dismiss();
                showProfile();
            }
        });
        dialog.show();
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("logged", false);
        editor.apply();
        startActivity(new Intent(getContext(), LoginActivity.class));
        requireActivity().finish();
    }
}
