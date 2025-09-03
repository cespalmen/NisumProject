package org.cespalmen.demorestapi.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import cpmPacks.ClsDatabase;
import cpmPacks.ClsTelefono;
import cpmPacks.ClsUsuario;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.core.io.support.PropertiesLoaderSupport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class UserController {

    private final PropertiesLoaderSupport propertiesLoaderSupport;

    private String buildMessage(String message){
        JSONObject obj = new JSONObject();
        obj.put("Error", message);
        return obj.toString();
    }

    public UserController(PropertiesLoaderSupport propertiesLoaderSupport) {
        this.propertiesLoaderSupport = propertiesLoaderSupport;
    }

    @PostMapping("/createTables")
    public String createTables()
    {
        ClsDatabase _clsDatabase = new ClsDatabase();
        _clsDatabase.createTables();
        return _clsDatabase.listTables();
    }

    @PostMapping("/createUser")
    public String createUser(@RequestBody JsonNode userTelefono)
    {
        JSONObject obj = new JSONObject(userTelefono.toString());
        String name = obj.getString("name");
        String email = obj.getString("email");
        String password = obj.getString("password");

        ClsUsuario _clsUsuario = new ClsUsuario();
        _clsUsuario.set_nombre(name);
        _clsUsuario.set_email(email);
        _clsUsuario.set_password(password);

        if (_clsUsuario.validaCorreo()) {
            if (_clsUsuario.validaPassword()) {
                if (_clsUsuario.existe().length() == 0) {

                    JSONArray telefonos = obj.getJSONArray(("phones"));
                    for (int i = 0; i < telefonos.length(); i++) {
                        String number = telefonos.getJSONObject(i).getString("number");
                        String citycode = telefonos.getJSONObject(i).getString("citycode");
                        String contrycode = telefonos.getJSONObject(i).getString("contrycode");

                        ClsTelefono _clsTelefono = new ClsTelefono();
                        _clsTelefono.set_numero(number);
                        _clsTelefono.set_citycode(citycode);
                        _clsTelefono.set_countrycode(contrycode);
                        _clsUsuario.get_clsTelefono().add(_clsTelefono);
                    }
                    _clsUsuario.save();
                    ClsDatabase _clsDatabase = new ClsDatabase();
                    return _clsDatabase.findUsuarioByUid(_clsUsuario.get_uid());
                }
                else
                    return buildMessage("El correo ya registrado");
            }
            else
                return buildMessage("Password mal formado (entre 8 y 20 caracteres, sin espacios en blanco, por lo menos un caracter especial, al menos una misúscula, al menos una mayúscula, al menos un digito.");
        }
        else
            return buildMessage("EMail mal formado");
    }

    @GetMapping("/listUsuarios")
    public String  listUsuarios()
    {
        ClsDatabase _clsDatabase = new ClsDatabase();
        return _clsDatabase.listUsuarios();
    }

    @GetMapping("/listTelefonos")
    public String  listTelefonos()
    {
        ClsDatabase _clsDatabase = new ClsDatabase();
        return _clsDatabase.listTelefonos();
    }

    @GetMapping("/message")
    public String showMessage(){
        return "Hello World";
    }
}
