package com.example.project_2_jbj8;

import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class CommunicateActivity extends AppCompatActivity {

    private Socket socket = null;
    private PrintWriter out = null;
    private Scanner in = null;
    private TextView tv;
    private String hostname;
    private int port;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_communicate);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);// got an error because i didnt have this in both main and communicate
        //define them in the scope of the class rather than oncreate  
        //int port;
        //String hostname;

        // Get the hostname from the intent

        Intent intent = getIntent();
        hostname = intent.getStringExtra(MainActivity.HOST_NAME);

        // Get the port from the intent.  Default port is 4000

        port = intent.getIntExtra(MainActivity.PORT, 4000);

        // get a handle on the TextView for displaying the status

        tv = (TextView) findViewById(R.id.text_answer);

        // Try to open the connection to the server
        
        //i removed the initial connection to the server because I wanted to handle all the logic sequentially in the sendQuestion method
        /* 
        try
        {
            socket = new Socket(hostname, port);

            out = new PrintWriter(socket.getOutputStream(), true);
            in = new Scanner(new InputStreamReader(socket.getInputStream()));

            tv.setText("Connected to server.");
        }
        catch (IOException e)  // socket problems
        {
            tv.setText("Problem: " + e.toString());
            socket = null;
        }
            */

    } // end onCreate

    public void sendQuestion(View view)
    {
        EditText etop = findViewById(R.id.edit_op);
        EditText etNum1 = findViewById(R.id.edit_num1);
        EditText etNum2 = findViewById(R.id.edit_num2);
      
        //String user_question;
        String answer;
        //boolean finished = false;
            // get the question to send to the server (place it in "user_question")
            //user_question = et.getText().toString().trim(); //toString and trim to clean the input so less erroneous cases that could bow the app up
            // YYY

            // if the (input) question is "quit", we're finished; let

            // the server know by sending it "quit".  Also, don't forget
            // to "raise the flag" locally.  Otherwise, just send the
            // question and get a response

            try
            {
              // reconnect each click (server handles one request then closes)
              socket = new Socket(hostname, port); //reconnect the socket each time
              out = new PrintWriter(socket.getOutputStream(), true); //reconnect the output writer each time
              in = new Scanner(new InputStreamReader(socket.getInputStream())); //reconnect the input scanner each time
              //send the user input to the server in this exact order :D : operation, num1, num2
              out.println(etop.getText().toString().trim().toLowerCase());
              out.println(etNum1.getText().toString().trim());
              out.println(etNum2.getText().toString().trim());
              //get the answer from server
              answer = in.nextLine();
              //display answer
              tv.setText("Answer: " + answer);
              //close connections
              out.close();
              in.close();
              socket.close();
              socket = null;
            }
            catch (IOException e)
            {
              tv.setText("Problem: " + e.toString());
            }

    } // end sendQuestion

} // end CommunicateActivity
