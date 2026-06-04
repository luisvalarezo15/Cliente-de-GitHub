package ec.edu.puce.githubclient

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ec.edu.puce.githubclient.ui.RepositoryListFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, RepositoryListFragment())
                .commit()
        }
    }
}