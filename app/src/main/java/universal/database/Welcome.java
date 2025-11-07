package universal.database;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class Welcome extends AppCompatActivity implements TextToSpeech.OnInitListener {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.welcome);

        BottomNavigationView navView = findViewById(R.id.nav_view);

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_tab0,
                R.id.nav_tab1,
                R.id.nav_tab2,
                R.id.nav_tab3)
                .build();



        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        //NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(navView, navController);

        tts = new TextToSpeech(getApplicationContext(), this);

    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_app, menu);

        MenuCompat.setGroupDividerEnabled(menu, true);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();



        // show settings
        if (id == R.id.action_settings) {

            Intent intent = new Intent(this, AppSettings.class);
            startActivity(intent);

            return true;
        }

        // show backup
        if (id == R.id.action_backup) {

            Intent intent = new Intent(this, AppBackup.class);
            startActivity(intent);

            return true;
        }

        // show guide
        if (id == R.id.action_guide) {

            startActivity(new Intent(this, AppGuide.class));
            return true;
        }

        // show about
        if (id == R.id.action_about) {

            startActivity(new Intent(this, AppAbout.class));
            return true;
        }


        // voice on/off
        if (id == R.id.action_switch) {
            boolean old = aloud;

            aloud = true;

            String result = "vorlesen";
            if (old) result = "leise";

            speak("");
            speak(result);
            aloud = !old;
        }


        return super.onOptionsItemSelected(item);
    }//menu

    static boolean aloud = false;

    static String prevSubject = "";
    public static void speak(String subject) {

        if (subject.equals(prevSubject)) return;

        prevSubject = subject;

        if (!aloud) return;

        tts.speak(subject, TextToSpeech.QUEUE_FLUSH, null, null);
        //Toast.makeText(getContext(), subject, Toast.LENGTH_SHORT).show();
    }

    static TextToSpeech tts;
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.GERMAN);

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(getApplicationContext(), "error tts", Toast.LENGTH_LONG).show();
            }

        }
    }

}