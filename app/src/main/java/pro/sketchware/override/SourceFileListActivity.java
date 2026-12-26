package pro.sketchware.override;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pro.sketchware.utility.FileUtil;

public class SourceFileListActivity extends Activity {

    public static final String EXTRA_SC_ID = "sc_id";
    public static final String EXTRA_MANIFEST_PATH = "manifest_path";
    public static final String EXTRA_JAVA_PATH = "java_path";
    public static final String EXTRA_LAYOUT_PATH = "layout_path";

    private final List<File> files = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final List<String> relativePaths = new ArrayList<>();
    private String scId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Full Source Editor");

        scId = getIntent().getStringExtra(EXTRA_SC_ID);
        String manifestPath = getIntent().getStringExtra(EXTRA_MANIFEST_PATH);
        String javaPath = getIntent().getStringExtra(EXTRA_JAVA_PATH);
        String layoutPath = getIntent().getStringExtra(EXTRA_LAYOUT_PATH);

        if (manifestPath != null && new File(manifestPath).isFile()) {
            addFile(new File(manifestPath), "AndroidManifest.xml");
        }
        if (javaPath != null) collect(new File(javaPath), new File(javaPath), "java/");
        if (layoutPath != null) {
            File resDir = new File(layoutPath).getParentFile();
            if (resDir != null) collect(resDir, resDir, "res/");
        }

        if (files.isEmpty()) {
            Toast.makeText(this,
                    "Belum ada file hasil generate. Run project sekali dulu, lalu buka lagi menu ini.",
                    Toast.LENGTH_LONG).show();
        }

        ListView listView = new ListView(this);
        listView.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, labels));
        setContentView(listView);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            File projectDataDir = new File(FileUtil.getExternalStorageDir()
                    + "/.sketchware/data/" + scId);
            Intent intent = new Intent(this, FullSourceEditorActivity.class);
            intent.putExtra(FullSourceEditorActivity.EXTRA_PROJECT_DATA_DIR,
                    projectDataDir.getAbsolutePath());
            intent.putExtra(FullSourceEditorActivity.EXTRA_GENERATED_FILE,
                    files.get(position).getAbsolutePath());
            intent.putExtra(FullSourceEditorActivity.EXTRA_RELATIVE_PATH,
                    relativePaths.get(position));
            startActivity(intent);
        });
    }

    private void collect(File root, File dir, String prefix) {
        File[] children = dir.listFiles();
        if (children == null) return;
        List<File> sorted = new ArrayList<>();
        Collections.addAll(sorted, children);
        Collections.sort(sorted, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        for (File child : sorted) {
            if (child.isDirectory()) {
                collect(root, child, prefix);
            } else if (child.getName().endsWith(".java")
                    || child.getName().endsWith(".kt")
                    || child.getName().endsWith(".xml")) {
                String relative = prefix + root.toURI().relativize(child.toURI()).getPath();
                addFile(child, relative);
            }
        }
    }

    private void addFile(File file, String relativePath) {
        files.add(file);
        relativePaths.add(relativePath);
        labels.add(relativePath);
    }
}
