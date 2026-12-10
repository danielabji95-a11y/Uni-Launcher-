package git.artdeell.mojo.fragments;

import static git.artdeell.mojo.Tools.openPath;
import static git.artdeell.mojo.Tools.shareLog;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;
import com.kdt.mcgui.mcVersionSpinner;

import git.artdeell.mojo.CustomControlsActivity;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.contracts.OpenDocumentWithExtension;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.FileUtils;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.prefs.LauncherPreferences;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";
    private static final String PREF_WALLPAPER = "launcher_wallpaper";

    private mcVersionSpinner mVersionSpinner;
    private ImageView mWallpaperView;
    private ImageView mAccountFace;
    private TextView mAccountName;
    private boolean introPlayed = false;

    private final ActivityResultLauncher<Object> mModInstallerLauncher =
        registerForActivityResult(
            new OpenDocumentWithExtension("jar"),
            data -> {
                if (data != null) {
                    Tools.launchModInstaller(requireContext(), data);
                }
            }
        );

    private final ActivityResultLauncher<String> mWallpaperPicker =
        registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            this::importWallpaper
        );

    private final SharedPreferences.OnSharedPreferenceChangeListener mPrefsListener =
        (preferences, key) -> {
            if ("selected_account_file".equals(key)) {
                updateAccountCard();
            }
            if (PREF_WALLPAPER.equals(key)) {
                applyWallpaper();
            }
        };

    public MainMenuFragment() {
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(
        @NonNull View view,
        @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        Button customControlButton =
            view.findViewById(R.id.custom_control_button);
        Button installJarButton =
            view.findViewById(R.id.install_jar_button);
        Button shareLogsButton =
            view.findViewById(R.id.share_logs_button);
        Button openDirectoryButton =
            view.findViewById(R.id.open_files_button);
        ImageButton editProfileButton =
            view.findViewById(R.id.edit_profile_button);
        Button playButton =
            view.findViewById(R.id.play_button);

        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);
        mWallpaperView = view.findViewById(R.id.bg_wallpaper);
        mAccountFace = view.findViewById(R.id.account_card_face);
        mAccountName = view.findViewById(R.id.account_card_name);

        customControlButton.setOnClickListener(v ->
            startActivity(new Intent(
                requireContext(),
                CustomControlsActivity.class
            ))
        );

        installJarButton.setOnClickListener(v ->
            runInstallerWithConfirmation()
        );

        editProfileButton.setOnClickListener(v ->
            mVersionSpinner.openProfileEditor(requireActivity())
        );

        playButton.setOnClickListener(v ->
            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true)
        );

        shareLogsButton.setOnClickListener(v ->
            shareLog(requireContext())
        );

        openDirectoryButton.setOnClickListener(v ->
            openGameDirectory(v.getContext())
        );

        customControlButton.setOnLongClickListener(v -> {
            Tools.swapFragment(
                requireActivity(),
                GamepadMapperFragment.class,
                GamepadMapperFragment.TAG,
                null
            );
            return true;
        });

        ImageButton wallpaperButton =
            view.findViewById(R.id.wallpaper_button);

        wallpaperButton.setOnClickListener(v ->
            showWallpaperDialog()
        );

        applyWallpaper();
        updateAccountCard();
        playIntro(view);
    }

    private void showWallpaperDialog() {
        String[] choices = {
            "Ilha ao amanhecer",
            "Noite com lanternas",
            "Aurora na neve",
            "Deserto ao pôr do sol",
            "Nether",
            "Cristais",
            "Escolher da galeria"
        };

        new AlertDialog.Builder(requireContext())
            .setTitle("Papel de parede")
            .setItems(choices, (dialog, which) -> {
                if (which == 6) {
                    mWallpaperPicker.launch("image/*");
                } else {
                    SharedPreferences prefs =
                        LauncherPreferences.DEFAULT_PREF;

                    if (prefs != null) {
                        prefs.edit()
                            .putString(PREF_WALLPAPER,
                                String.valueOf(which))
                            .apply();
                    }
                    applyWallpaper();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void applyWallpaper() {
        if (mWallpaperView == null || !isAdded()) return;

        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        String selected = prefs == null
            ? "0"
            : prefs.getString(PREF_WALLPAPER, "0");

        if ("custom".equals(selected)) {
            File customFile = new File(
                requireContext().getFilesDir(),
                "wallpaper_custom.jpg"
            );

            if (customFile.exists()) {
                Bitmap bitmap =
                    BitmapFactory.decodeFile(customFile.getAbsolutePath());

                if (bitmap != null) {
                    mWallpaperView.setImageBitmap(bitmap);
                    return;
                }
            }
        }

        int index = 0;
        try {
            index = Integer.parseInt(selected);
        } catch (Exception ignored) {
            index = 0;
        }

        if (index < 0 || index > 5) index = 0;

        int resourceId = getResources().getIdentifier(
            "uni_wall_" + (index + 1),
            "drawable",
            requireContext().getPackageName()
        );

        if (resourceId != 0) {
            mWallpaperView.setImageResource(resourceId);
        }
    }

    private void importWallpaper(Uri uri) {
        if (uri == null || !isAdded()) return;

        try (InputStream input =
                 requireContext().getContentResolver().openInputStream(uri)) {

            if (input == null) {
                throw new Exception("Não foi possível abrir a imagem.");
            }

            Bitmap bitmap = BitmapFactory.decodeStream(input);

            if (bitmap == null) {
                throw new Exception("Imagem inválida.");
            }

            File destination = new File(
                requireContext().getFilesDir(),
                "wallpaper_custom.jpg"
            );

            try (FileOutputStream output =
                     new FileOutputStream(destination)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output);
                output.flush();
            }

            SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
            if (prefs != null) {
                prefs.edit()
                    .putString(PREF_WALLPAPER, "custom")
                    .apply();
            }

            mWallpaperView.setImageBitmap(bitmap);

            Toast.makeText(
                requireContext(),
                "Papel de parede atualizado!",
                Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                requireContext(),
                "Erro ao importar imagem: " + e.getMessage(),
                Toast.LENGTH_LONG
            ).show();
        }
    }

    private void updateAccountCard() {
        if (mAccountName == null || mAccountFace == null) return;

        try {
            Account account = Accounts.getCurrent();

            if (account == null) {
                mAccountName.setText("Nenhuma conta");
                mAccountFace.setImageResource(R.drawable.ic_nav_user);
                return;
            }

            String username = account.username;

            if (username == null || username.trim().isEmpty()) {
                username = "Conta ativa";
            }

            mAccountName.setText(username);

            Bitmap face = account.getSkinFace();

            if (face != null) {
                mAccountFace.setImageBitmap(face);
            } else {
                mAccountFace.setImageResource(R.drawable.ic_nav_user);
            }

        } catch (Exception e) {
            mAccountName.setText("Conta indisponível");
            mAccountFace.setImageResource(R.drawable.ic_nav_user);
        }
    }

    private void playIntro(View root) {
        if (introPlayed) return;
        introPlayed = true;

        int[] ids = {
            R.id.side_bar,
            R.id.hero_title,
            R.id.hero_subtitle,
            R.id.wallpaper_button,
            R.id.cards_row,
            R.id._background_display_view,
            R.id.mc_version_spinner,
            R.id.edit_profile_button,
            R.id.play_button
        };

        long delay = 0;

        for (int id : ids) {
            View item = root.findViewById(id);
            if (item == null) continue;

            item.setAlpha(0f);
            item.setTranslationY(12f);

            item.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(380)
                .start();

            delay += 45;
        }
    }

    private void openGameDirectory(Context context) {
        Instance instance = Instances.loadSelectedInstance();

        if (instance == null) {
            Toast.makeText(
                context,
                R.string.no_instance,
                Toast.LENGTH_LONG
            ).show();
            return;
        }

        File gameDirectory = instance.getGameDirectory();

        if (FileUtils.ensureDirectorySilently(gameDirectory)) {
            openPath(context, gameDirectory, false);
        } else {
            Toast.makeText(
                context,
                R.string.gamedir_open_failed,
                Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        ExtraCore.setValue(
            ExtraConstants.REFRESH_ACCOUNT_SPINNER,
            true
        );

        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;

        if (prefs != null) {
            prefs.registerOnSharedPreferenceChangeListener(mPrefsListener);
        }

        updateAccountCard();
        applyWallpaper();
    }

    @Override
    public void onPause() {
        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;

        if (prefs != null) {
            prefs.unregisterOnSharedPreferenceChangeListener(mPrefsListener);
        }

        super.onPause();
    }

    private void runInstallerWithConfirmation() {
        if (!ProgressLayout.ensureNoOngoingTasks(requireContext())) return;
        mModInstallerLauncher.launch(null);
    }
}
