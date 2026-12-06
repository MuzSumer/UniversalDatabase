package org.database;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.database.guide.TestDiagramActivity;
import org.universal.UniversalDiagramUtil;
import org.universal.database.R;
import org.universal.model.dialog.Voice;


public class Welcome extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // voice
        Voice.setup(getApplicationContext());


        // 1000 icons
        UniversalDiagramUtil.installSymbolSet(1000, "uf1000/uf_large", "", ".png", 0);

        // lotus icons
        //UniversalDiagramUtil.installSymbolSet(155, "lotus", "actn", ".gif", 3);

        // not existent
        //UniversalDiagramUtil.installSymbolSet(10, "e", "e", ".gif", 0);
        //returns 10 runtime generated symbols


        setContentView(R.layout.welcome_drawer);

        BottomNavigationView navView = findViewById(R.id.nav_view);

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_tab0,
                R.id.nav_tab1,
                R.id.nav_tab2,
                R.id.nav_tab3)
                .build();



        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(navView, navController);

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
        if (id == R.id.menu_action_backup) {

            Intent intent = new Intent(this, AppBackup.class);
            startActivity(intent);

            return true;
        }

        // show guide
        if (id == R.id.menu_action_view_switch) {

            startActivity(new Intent(this, AppGuide.class));
            return true;
        }

        // test
        if (id == R.id.action_test) {

            Intent intent = new Intent(Welcome.this, TestDiagramActivity.class);
            startActivity(intent);

            return true;
        }

        // show about
        if (id == R.id.action_about) {

            startActivity(new Intent(this, AppAbout.class));
            return true;
        }


        // voice on/off
        if (id == R.id.menu_action_voice_switch) {
            Voice.toggleAloud(getApplicationContext());
        }


        return super.onOptionsItemSelected(item);
    }//menu


}