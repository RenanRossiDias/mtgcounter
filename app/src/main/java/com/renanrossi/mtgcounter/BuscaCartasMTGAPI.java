package com.renanrossi.mtgcounter;


import android.support.annotation.Nullable;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;

import io.magicthegathering.javasdk.api.CardAPI;
import io.magicthegathering.javasdk.api.MTGAPI;
import io.magicthegathering.javasdk.exception.HttpRequestFailedException;
import okhttp3.Headers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class BuscaCartasMTGAPI {


    private int pagina;
    private int paginas;
    private int qtdResultados;


    private ArrayList <String> filtros;
    private String filtroPagina;
    private Response response;

    private static final String RESOURCE_PATH = "cards";
    protected static String ENDPOINT = "https://api.magicthegathering.io/v1";
    protected static OkHttpClient CLIENT = new OkHttpClient();
    private static String DELIM_LINK = ",";
    private static String DELIM_LINK_PARAM = ";";
    private static String TOTAL_COUNT_RESPONSE = "Total-Count";

    private static String PAGE_LINK_REQUEST = "page=";
    private static String DELIM_LINK_RESPONSE = ">";
    private static String DELIM_LINK_FILTER = "&";


    public BuscaCartasMTGAPI(@Nullable ArrayList <String> filtros){
        this.filtros = filtros;
        pagina = 1;
        paginas = 1;
        filtroPagina = PAGE_LINK_REQUEST + pagina;
        this.filtros.add(filtroPagina);
    }


    /**
     * Make an HTTP GET request to the given path and map the object under the
     * given key in the JSON of the response to the Java {@link Class} of type
     * {@link TYPE}.
     *
     * @param path Controlled by what is calling the function, currently "sets" or "cards"
     * depending on the calling class.
     * @param key The key for the JSON element we are looking for.
     * @param expectedClass The class type we are expecting to get back.
     * @return Object of the requested type if found.
     */
    protected <TYPE> TYPE get(String path, String key,
                              Class<TYPE> expectedClass) {
        Gson deserializer = new GsonBuilder().create();
        JsonObject jsonObject = getJsonObject(path, deserializer).get(0);
        return deserializer.fromJson(jsonObject.get(key),
                expectedClass);
    }

    /**
     * Make an HTTP GET request to the given path and map the array under the
     * given key in the JSON of the response to a {@link ArrayList} of type
     * {@link TYPE}.
     *
     * @param path Controlled by what is calling the function, currently "sets" or "cards"
     * depending on the calling class.
     * @param key The key for the JSON element we are looking for.
     * @param expectedClass The class type we are expecting to get back.
     * @return a {@link ArrayList} of {@link TYPE}
     */
    protected <TYPE> ArrayList<TYPE> getList(String path, String key,
                                             Class<TYPE> expectedClass) {
        Gson deserializer = new GsonBuilder().create();
        ArrayList<TYPE> toReturn = new ArrayList<>();
        ArrayList<JsonObject> jsonObjectList = getJsonObject(path, deserializer);

        for(JsonObject jsonObject : jsonObjectList) {
            for (JsonElement jsonElement :
                    jsonObject.get(key).getAsJsonArray()) {
                toReturn.add(deserializer.fromJson(
                        jsonElement, expectedClass));
            }
        }

        return toReturn;
    }


    /**
     * Deserialize the object to the type expected.
     *
     * @param path Controlled by what is calling the function, currently "sets" or "cards"
     * depending on the calling class.
     * @param deserializer {@link Gson} object that will be used to deserialize the JSON returned
     * from the web API.
     * @return The parsed {@link JsonObject}
     */
    private ArrayList<JsonObject> getJsonObject(String path, Gson deserializer) {
        String url = String.format("%s/%s", ENDPOINT, path);
        Request request = new Request.Builder().url(url).build();
        try {
            response = CLIENT.newCall(request).execute();
            qtdResultados = Integer.valueOf(response.headers().get(TOTAL_COUNT_RESPONSE));
            for(int i = 0 ; i < response.headers().size() ; i++){
                System.out.println(String.format("(BuscaCartasMTGAPI) getJsonObject - Header %d: %s - %s", i, response.headers().name(i), response.headers().value(i)));
            }

            ArrayList<JsonObject> objectList = new ArrayList<>();
            String linkHeader = response.headers().get("Link");


            if (linkHeader == null || linkHeader.isEmpty() || path.contains("page=")) {
                objectList.add(deserializer.fromJson(response.body().string(), JsonObject.class));

            if(linkHeader != null && !linkHeader.isEmpty()) {
                String[] linkStrings = linkHeader.split(DELIM_LINK);
                ArrayList<String[]> paramList = new ArrayList<>();
                for (String link : linkStrings) {
                    paramList.add(link.split(DELIM_LINK_PARAM));
                }
                for (int i = 0; i < paramList.size(); i++) {
                    for (int j = 0; j < paramList.get(i).length; j++) {
                        if (paramList.get(i)[j].contains("last")) {
                            String params = (paramList.get(i)[j - 1]);

                            paginas = Integer.parseInt(params.substring(
                                    params.indexOf(PAGE_LINK_REQUEST) + PAGE_LINK_REQUEST.length(),
                                    params.indexOf(DELIM_LINK_FILTER, params.indexOf(PAGE_LINK_REQUEST)) >= 0 ? params.indexOf(DELIM_LINK_FILTER, params.indexOf(PAGE_LINK_REQUEST)) : params.indexOf(DELIM_LINK_RESPONSE)
                            ));
                        }
                    }
                }
            }
                return objectList;
            } else {

                int numberOfPages = 0;
                String[] linkStrings = linkHeader.split(DELIM_LINK);
                ArrayList<String[]> paramList = new ArrayList<>();
                for (String link : linkStrings) {
                    paramList.add(link.split(DELIM_LINK_PARAM));
                }

/*
                for (String[] params : paramList) {
                    if (params[1].contains("last")) {
                        System.out.println("StringToBeParsed: " + params[0].split("page=")[1].replace(">", ""));
                        numberOfPages = Integer.parseInt(params[0].split("page=")[1].replace(">", ""));
                    }
                }
*/

                for (String[] params : paramList) {
                    if (params[1].contains("last")) {
                        numberOfPages = Integer.parseInt(params[0].substring(params[0].indexOf(PAGE_LINK_REQUEST) + PAGE_LINK_REQUEST.length(),params[0].indexOf(DELIM_LINK_FILTER, params[0].indexOf(PAGE_LINK_REQUEST)) >= 0 ?  params[0].indexOf(DELIM_LINK_FILTER, params[0].indexOf(PAGE_LINK_REQUEST)) :params[0].indexOf(DELIM_LINK_RESPONSE)));
                    }
                }

                objectList.add(deserializer.fromJson(response.body().string(), JsonObject.class));

                if (!url.contains("?")) {
                    url += "?";
                }

                for(int i = 1; i <= numberOfPages; i++){
                    request = new Request.Builder().url(url + "&page=" + i).build();
                    response = CLIENT.newCall(request).execute();
                    objectList.add(deserializer.fromJson(response.body().string(), JsonObject.class));
                }

                return objectList;
            }
        } catch (IOException e) {
            throw new HttpRequestFailedException(e);
        }

    }

    /**
     * Get the list of objects with a filter if there is anything that matches the filters.
     *
     * @param path Controlled by what is calling the function, currently "sets" or "cards"
     * depending on the calling class.
     * @param key The key for the JSON element we are looking for.
     * @param expectedClass The class type we are expecting to get back.
     * @param filters List of filters we want to apply to the search, you can see a full list of
     * accepted filters at <a href="https://docs.magicthegathering.io/#overview">the web API docs</a>
     * @return List of found cards.
     */
    protected <TYPE> ArrayList<TYPE> getList(String path, String key,
                                             Class<TYPE> expectedClass, ArrayList<String> filters) {
        String tempPath = path;
        tempPath += "?";

        for (String filter :
                filters) {
            tempPath += "&" + filter;
        }

        return getList(tempPath, key, expectedClass);
    }


    public ArrayList<MtgCard> iniciarNovaBusca(){

        return getList(RESOURCE_PATH, "cards", MtgCard.class, filtros);
    }


    public boolean existeProximaPagina(){
        return pagina < paginas;
    }

    public ArrayList<MtgCard> proximaPagina (){

        for(int i = 0; i < filtros.size() ; i++){
            if(filtros.get(i).contains(PAGE_LINK_REQUEST)){
                filtros.remove(i);
                break;
            }
        }

        filtroPagina = (PAGE_LINK_REQUEST + ++pagina);
        filtros.add(filtroPagina);

        return getList(RESOURCE_PATH, "cards", MtgCard.class, filtros);
    }


    public void setPaginaAnterior(){
        if(pagina > 1){
            pagina --;
        }
    }

    public int getQtdResultados() {
        return qtdResultados;
    }
}
