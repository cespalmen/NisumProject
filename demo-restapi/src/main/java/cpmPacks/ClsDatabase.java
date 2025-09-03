package cpmPacks;

import org.json.JSONObject;

import java.sql.*;

public class ClsDatabase {

    Connection con;
    Statement stmt;
    ResultSet rs;

    public ClsDatabase() {
        stmt = null;
        rs = null;
        try {
            Class.forName("org.hsqldb.jdbc.JDBCDriver");
            con = DriverManager.getConnection("jdbc:hsqldb:mem:.", "SA", "");
            execute("SET DATABASE DEFAULT INITIAL SCHEMA PUBLIC;");
            createTables();
            //listTables();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Connection get_Con()        {return con;}

    public void createTables() {
        String sqlLine = //"drop table if exists tblUsuarios;" +
                "create table if not exists tblUsuarios (\n" +
                "\tuid char(64) not null,\n" +
                "\tname char(64) not null,\n" +
                "\temail char(128) not null,\n" +
                "\tpassword char(64) not null,\n" +
                "\tcreado timestamp default current_timestamp,\n" +
                "\tmodificado timestamp default current_timestamp,\n" +
                        "\tlastLogin timestamp default current_timestamp,\n" +
                        "\ttoken char(64) not null,\n" +
                        "\tactivo char(1) default 'N'\n" +
                ");";
        execute(sqlLine);
        sqlLine = //"drop table if exists tblTelefonos;" +
                "create table if not exists tblTelefonos (\n" +
                "\tuid char(64) not null,\n" +
                "\tuidUser char(64) not null,\n" +
                "\tnumero char(16) not null,\n" +
                "\tcitycode char(1),\n" +
                "\tcountrycode char(3)\n" +
                ");";
        execute(sqlLine);
    }

    public String listTables() {
        String sqlLine = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.SYSTEM_TABLES WHERE TABLE_TYPE = 'TABLE';";
        //System.out.println(sqlLine);
        JSONObject obj = new JSONObject();
        try {
            stmt = con.createStatement();
            rs = stmt.executeQuery(sqlLine);
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                obj.append("Tablas", tableName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return obj.toString();
    }

    public String listUsuarios() {
        String sqlLine = "SELECT * FROM tblUsuarios";
        //System.out.println(sqlLine);
        String salida = "";
        try {
            stmt = con.createStatement();
            rs = stmt.executeQuery(sqlLine);
            while (rs.next()) {
                String tmp = rs.getString("EMAIL") + "\t"  + rs.getString("CREADO");
                salida = salida + tmp + "\n";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salida;
    }

    public String listTelefonos() {
        String sqlLine = "SELECT * FROM tblTelefonos";
        //System.out.println(sqlLine);
        String salida = "";
        try {
            stmt = con.createStatement();
            rs = stmt.executeQuery(sqlLine);
            while (rs.next()) {
                String tmp = rs.getString("COUNTRYCODE").trim() + "-" + rs.getString("CITYCODE").trim() + "-" + rs.getString("NUMERO").trim();
                salida = salida + tmp + "\n";
//                System.out.println(tmp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salida;
    }

    public String findUsuarioByUid(String uid) {
        String sqlLine = String.format("SELECT * FROM tblUsuarios where uid='%s'", uid);
        //System.out.println(sqlLine);
        String salida = "";
        try {
            stmt = con.createStatement();
            rs = stmt.executeQuery(sqlLine);
            if (rs.next()) {
               ClsUsuario clsUsuario = new ClsUsuario();
               clsUsuario.set_uid(rs.getString("uid").trim());
               clsUsuario.set_nombre(rs.getString("name").trim());
               clsUsuario.set_email(rs.getString("email").trim());
               clsUsuario.set_password(rs.getString("password").trim());
               clsUsuario.set_created(rs.getTimestamp("creado"));
               clsUsuario.set_updated(rs.getTimestamp("modificado"));
               clsUsuario.set_lastLogin(rs.getTimestamp("lastLogin"));
               clsUsuario.set_token(rs.getString("token"));
               clsUsuario.set_activo(rs.getBoolean("activo"));
               salida = clsUsuario.show().toString();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salida;
    }

    public void close() {
        try {
            con.close();
        }  catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean execute(String sqlLine) {
        //System.out.println("ClsDatabase.execute");
        //System.out.println(sqlLine);
        boolean salida = false;
        try {
            stmt = con.createStatement();
            salida = stmt.execute(sqlLine);
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return salida;
    }

}
