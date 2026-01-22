package ro.pub.cs.systems.eim.practicaltest02v10.network;

import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import com.bumptech.glide.Glide;

import ro.pub.cs.systems.eim.practicaltest02v10.general.Constants;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Utilities;

public class ClientThread extends Thread {

    private final String address;
    private final int port;

    private final String pokemonName;
    private ImageView pokemonImage;
    private TextView abilitiesTv, typesTv;

    private Socket socket;

    public ClientThread(String address, int port, String pokemonName, TextView abilitiesTv, TextView typesTv, ImageView pokemonImage) {
        this.address = address;
        this.port = port;
        this.pokemonName = pokemonName;
        this.abilitiesTv = abilitiesTv;
        this.typesTv = typesTv;
        this.pokemonImage = pokemonImage;
    }

    @Override
    public void run() {
        try {
            socket = new Socket(address, port);
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);
            printWriter.println(pokemonName);
            printWriter.flush();
            String line = bufferedReader.readLine();
            if (line != null) {
                String[] parts = line.split(";");

                if (parts.length >= 3) {
                    String abilities = parts[0];
                    String types = parts[1];
                    String url = parts[2];

                    pokemonImage.post(() -> {
                        abilitiesTv.setText("Ability: " + abilities);
                        typesTv.setText("Type: " + types);

                        Glide.with(pokemonImage.getContext())
                                .load(url)
                                .into(pokemonImage);
                    });
                }
            }
        } catch (IOException ioException) {
            Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    Log.e(Constants.TAG, "[CLIENT THREAD] An exception has occurred: " + ioException.getMessage());
                }
            }
        }
    }

}
