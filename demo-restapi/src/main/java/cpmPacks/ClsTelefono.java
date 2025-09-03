package cpmPacks;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class ClsTelefono extends ClsDatabase{

    private static final String TABLENAME = "tblTelefonos";

    private String _uid;
    private String _numero;
    private String _citycode;
    private String _countrycode;

    public ClsTelefono() {
        super();
        _uid = UUID.randomUUID().toString();
        _numero = "";
        _citycode = "";
        _countrycode = "";
    }

    public String get_uid()                             {return _uid;}
    public void set_uid(String _uid)                    {this._uid = _uid;}
    public String get_numero()                          {return _numero;}
    public void set_numero(String _numero)              {this._numero = _numero;}
    public String get_citycode()                        {return _citycode;}
    public void set_citycode(String _citycode)          {this._citycode = _citycode;}
    public String get_countrycode()                     {return _countrycode;}
    public void set_countrycode(String _countrycode)    {this._countrycode = _countrycode;}

    public int existePhone(String userUid) {
        //System.out.print("ClsTelefono.existePhone()");
        int salida = 1; // no existe
        try {
            stmt = this.get_Con().createStatement();
            String sqlLine = String.format("select uid from %s where uidUser='%s' and trim(countrycode)='%s' and trim(citycode)='%s' and trim(numero)='%s'",
                    TABLENAME, userUid, _countrycode, _citycode, _numero);
            //System.out.println(sqlLine);
            rs = stmt.executeQuery(sqlLine);
            if (rs.next())
                salida = 0;  // SI EXISTE
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        //System.out.println(":" + salida);
        return salida;
    }

    public boolean execute(String sqlLine) {
        //System.out.print("ClsTelefono.execute()");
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

    public int save(String userUid) {
        int salida = -1;    // error
        if (this.existePhone(userUid) == 1) {
            String sqlLine = "insert into tblTelefonos values ('" + _uid + "', '" + userUid + "', '"+ _numero + "', '" +  _citycode + "', '" + _countrycode + "')";
            //System.out.println(sqlLine);
            if (this.execute(sqlLine))
                salida = 0;         // OK
            else
                salida = -2;        // error al insertar
        } else {
            salida = -3;            // ya existe el email
        }
        return salida;
    }
}
