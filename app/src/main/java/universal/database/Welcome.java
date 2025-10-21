package universal.database;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

public class Welcome extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.welcome);

        BottomNavigationView navView = findViewById(R.id.nav_view);

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_tab0,
                R.id.nav_tab1,
                R.id.nav_tab2)
                .build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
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



        return super.onOptionsItemSelected(item);
    }//menu
}