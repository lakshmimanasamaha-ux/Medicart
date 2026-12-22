package com.medicart.util;
import java.sql.*; import java.util.Properties;
public final class DBConnection {
 private static Connection connection; private DBConnection(){}
 public static synchronized Connection getConnection() throws SQLException {
  if(connection==null||connection.isClosed()){Properties p=PropertyUtil.getProperties();connection=DriverManager.getConnection(PropertyUtil.getPropertyString(),p.getProperty("db.username"),p.getProperty("db.password"));}
  return connection;
 }
 /** A fresh connection for repository operations, allowing safe parallel work. */
 public static Connection openConnection() throws SQLException {
  Properties p=PropertyUtil.getProperties();
  return DriverManager.getConnection(PropertyUtil.getPropertyString(),p.getProperty("db.username"),p.getProperty("db.password"));
 }
 public static synchronized void close(){if(connection!=null)try{connection.close();}catch(SQLException ignored){}connection=null;}
}
