package ro.pub.cs.systems.eim.practicaltest02v10.network;

import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URLEncoder;

import cz.msebera.android.httpclient.HttpResponse;
import cz.msebera.android.httpclient.client.HttpClient;
import cz.msebera.android.httpclient.client.methods.HttpGet;
import cz.msebera.android.httpclient.impl.client.DefaultHttpClient;
import cz.msebera.android.httpclient.util.EntityUtils;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Constants;
import ro.pub.cs.systems.eim.practicaltest02v10.general.Utilities;

public class CommunicationThread extends Thread {

    private final ServerThread serverThread;
    private final Socket socket;

    public CommunicationThread(ServerThread serverThread, Socket socket) {
        this.serverThread = serverThread;
        this.socket = socket;
    }

    @Override
    public void run() {
        if (socket == null) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] Socket is null!");
            return;
        }
        try {
            BufferedReader bufferedReader = Utilities.getReader(socket);
            PrintWriter printWriter = Utilities.getWriter(socket);

            String pokemonName = bufferedReader.readLine();
            if (pokemonName == null || pokemonName.isEmpty()) return;
            Log.i(Constants.TAG, "Getting data for pokemon: " + pokemonName);

            HttpClient httpClient = new DefaultHttpClient();
            HttpGet httpGet = new HttpGet(Constants.WEB_SERVICE_ADDRESS + pokemonName.toLowerCase());
            HttpResponse httpResponse = httpClient.execute(httpGet);
            String pageSourceCode = EntityUtils.toString(httpResponse.getEntity());

            JSONObject content = new JSONObject(pageSourceCode);
            JSONObject sprites = content.getJSONObject("sprites");
            String imageUrl = sprites.getString("front_default");

            JSONArray abilitiesArray = content.getJSONArray("abilities");
            StringBuilder abilitiesSb = new StringBuilder();
            JSONObject abilityObj = abilitiesArray.getJSONObject(0).getJSONObject("ability");
            abilitiesSb.append(abilityObj.getString("name"));

            JSONArray typesArray = content.getJSONArray("types");
            StringBuilder typesSb = new StringBuilder();
            JSONObject typeObj = typesArray.getJSONObject(0).getJSONObject("type");
            typesSb.append(typeObj.getString("name"));

//            printWriter.println(abilitiesSb);
//            printWriter.println(typesSb);
//            printWriter.println(imageUrl);
//            printWriter.flush();
            String result = abilitiesSb.toString() + ";" + typesSb.toString() + ";" + imageUrl;
            printWriter.println(result);
            printWriter.flush();

        } catch (IOException | JSONException ioException) {
            Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ioException) {
                Log.e(Constants.TAG, "[COMMUNICATION THREAD] An exception has occurred: " + ioException.getMessage());
            }
        }
    }

}
