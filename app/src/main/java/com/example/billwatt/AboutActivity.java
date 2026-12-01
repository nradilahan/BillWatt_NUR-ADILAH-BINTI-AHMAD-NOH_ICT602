package com.example.billwatt;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.Button;
import android.widget.TextView;
import androidx.core.text.HtmlCompat;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);
        TextView tvGithubLink = findViewById(R.id.tvGithubLink);
        String linkHtml = "<a href=\"https://github.com/nradilahan/BillWatt_NUR-ADILAH-BINTI-AHMAD-NOH_ICT602\">View in Website</a>";

        Button btnBackAbout = findViewById(R.id.btnBackAbout);
        btnBackAbout.setOnClickListener(v -> finish());

        tvGithubLink.setText(HtmlCompat.fromHtml(linkHtml, HtmlCompat.FROM_HTML_MODE_LEGACY));
        tvGithubLink.setMovementMethod(LinkMovementMethod.getInstance());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}