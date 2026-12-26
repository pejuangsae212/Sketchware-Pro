package pro.sketchware.override;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class FullSourceEditorActivity extends Activity {

    public static final String EXTRA_PROJECT_DATA_DIR = "project_data_dir";
    public static final String EXTRA_GENERATED_FILE = "generated_file";
    public static final String EXTRA_RELATIVE_PATH = "relative_path";

    private EditText editor;
    private File projectDataDir;
    private String relativePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        projectDataDir = new File(getIntent().getStringExtra(EXTRA_PROJECT_DATA_DIR));
        relativePath = getIntent().getStringExtra(EXTRA_RELATIVE_PATH);
        String generatedPath = getIntent().getStringExtra(EXTRA_GENERATED_FILE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#1E1E1E"));

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.END);

        Button reset = new Button(this);
        reset.setText("Reset");
        Button save = new Button(this);
        save.setText("Save Override");
        toolbar.addView(reset);
        toolbar.addView(save);
        root.addView(toolbar);

        editor = new EditText(this);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setTextSize(13);
        editor.setTextColor(Color.WHITE);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setHorizontallyScrolling(true);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(editor);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        setTitle(relativePath);

        try {
            String content;
            if (OverrideManager.hasOverride(projectDataDir, relativePath)) {
                content = OverrideManager.readOverride(projectDataDir, relativePath);
            } else {
                content = new String(Files.readAllBytes(new File(generatedPath).toPath()),
                        StandardCharsets.UTF_8);
            }
            editor.setText(content);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal baca file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        save.setOnClickListener(v -> {
            try {
                OverrideManager.saveOverride(projectDataDir, relativePath,
                        editor.getText().toString());
                Toast.makeText(this, "Tersimpan, akan dipakai saat build", Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Gagal simpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        reset.setOnClickListener(v -> {
            OverrideManager.deleteOverride(projectDataDir, relativePath);
            Toast.makeText(this, "Override dihapus, balik ke hasil block", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
