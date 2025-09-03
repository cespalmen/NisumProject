package cpmPacks;

import org.json.JSONObject;

import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ClsUsuario extends ClsDatabase {

    private static final String TABLENAME = "tblUsuarios";

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern pattern = Pattern.compile(EMAIL_REGEX);

    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&amp;+=])(?=\\S+$).{8,20}$";
    private static final Pattern patternPassword = Pattern.compile(PASSWORD_REGEX);

    private String _uid;
    private String _nombre;
    private String _email;
    private String _password;
    private Timestamp _created;
    private Timestamp _updated;
    private Timestamp _lastLogin;
    private String _token;
    private boolean _activo;
    ArrayList<ClsTelefono> _clsTelefono;

    public ClsUsuario() {
        super();
        _uid = UUID.randomUUID().toString();
        _nombre = "";
        _email = "";
        _password = "";
        _created = new Timestamp(System.currentTimeMillis());
        _updated = null;
        _lastLogin = null;
        _token = UUID.randomUUID().toString();
        _activo = false;

        _clsTelefono = new ArrayList();
    }

    public String get_uid()                         {return _uid;}
    public void set_uid(String _uid)                {this._uid = _uid;}
    public String get_nombre()                      {return _nombre;}
    public void set_nombre(String _nombre)          {this._nombre = _nombre;}
    public String get_email()                       {return _email;}
    public void set_email(String _email)            {this._email = _email;}
    public String get_password()                    {return _password;}
    public void set_password(String _telefono)      {this._password = _telefono;}
    public Timestamp get_created()                  {return _created;}
    public void set_created(Timestamp _created)     {this._created = _created;}
    public Timestamp get_updated()                  {return _updated;}
    public void set_updated(Timestamp _updated)     {this._updated = _updated;}
    public Timestamp get_lastLogin()                {return _lastLogin;}
    public void set_lastLogin(Timestamp _lastLogin) {this._lastLogin = _lastLogin;}
    public String get_token()                       {return _token;}
    public void set_token(String _token)            {this._token = _token;}
    public boolean is_activo()                      {return _activo;}
    public void set_activo(boolean _activo)         {this._activo = _activo;}

    public ArrayList<ClsTelefono>  get_clsTelefono() {return _clsTelefono;}

    public boolean validaCorreo(){
        if (_email.length() ==0)
            return false;
        Matcher matcher = pattern.matcher(_email);
        return matcher.matches();
    }

    public boolean validaPassword() {
        if (_password.length() ==0)
            return false;
        Matcher m = patternPassword.matcher(_password);
        return m.matches();
    }

    public String existe() {
        //System.out.print("ClsUsuario.existe");
        String salida = ""; // no existe
        try {
            stmt = this.get_Con().createStatement();
            String sqlLine = "SELECT uid FROM " + TABLENAME +" WHERE email='" + _email + "'";
            rs = stmt.executeQuery(sqlLine);
            if (rs.next())
                salida = rs.getString("uid").trim();  // SI EXISTE
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        //System.out.println(":" + salida);
        return salida;
    }

    public boolean execute(String sqlLine) {
        //System.out.print("ClsUsuario.execute()");
        boolean salida = false;
        try {
            stmt = con.createStatement();
            salida = stmt.execute(sqlLine);
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        //System.out.println(":" + salida);
        return salida;
    }

    public int save() {
        //System.out.println("ClsUsuario.save()");
        int salida = -1; // error
        String userUid = this.existe();
        if (userUid.length() == 0) {
            String sqlLine = "INSERT INTO " + TABLENAME + " (uid, name, email, password, token) " +
                    " values ('" + _uid + "', '" + _nombre + "', '" + _email + "', '" + _password + "', '" + _token + "')";
            //System.out.println(sqlLine);
            if (this.execute(sqlLine))
                salida = 0;         // OK
            else
                salida = -2;        // error al insertar
        } else {
            salida = -3;            // ya existe el email
        }
        this.close();

        for (int i = 0; i < _clsTelefono.size(); i++) {
            _clsTelefono.get(i).save(userUid);
        }
        return 1;
    }

    public JSONObject show() {
        JSONObject obj = new JSONObject();
        obj.put("UID", _uid);
        obj.put("NOMBRE", _nombre);
        obj.put("EMAIL", _email);
        obj.put("PASSWORD", _password);
        obj.put("CREADO", _created);
        obj.put("ACTUALIZADO", _updated);
        obj.put("LAST LOGIN", _lastLogin);
        obj.put("TOKEN", _token);
        obj.append("ACTIVO", _activo);
        return obj;
    }
}
