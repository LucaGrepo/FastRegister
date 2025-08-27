package com.example;

//ventana que saldra al presionar "Consultar". sus funciones seran: permitir buscar
//registros por apellido o dni, luego mostrara cada registro relacionado con su fecha y demas.
//tendrá scroller por si existen muchos registros relacionados, al clickear en uno, saldrá otra
//ventana con el fichero y su info completa.

import java.util.ArrayList;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConsultarR implements ActionListener {

    long DNIHolder = 0;
    private final JTextField searchField;
    private final DefaultListModel<String> listModel;
    private final JList<String> resultList;

    private Connection conn;

    public ConsultarR(Connection conn) {
        this.conn = conn;

        JFrame frame = new JFrame("Consultar");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 200);
        frame.setLocationRelativeTo(null); 
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        searchField = new JTextField("Ingrese DNI o APELLIDO");
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.addActionListener(this);
        panel.add(searchField, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        resultList = new JList<>(listModel);
        resultList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultList);
        panel.add(scrollPane, BorderLayout.CENTER);

        resultList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // doble click
                    int index = resultList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        String selected = listModel.getElementAt(index);
                        // Usando el formato: nombre apellido fecha dni
                        String[] parts = selected.split(" ");
                        if (parts.length < 4) return; // un check de seguridad, por las dudas

                        String fecha = parts[parts.length - 2];
                        String dni = parts[parts.length - 1];

                        // Consultado a la base de datos para obtener el registro completo del campo seleccionado en la lista (dni y fecha).
                        try {
                            String query = "SELECT * FROM users WHERE dni = ? AND fecha = ?";
                            PreparedStatement stmt = conn.prepareStatement(query);
                            stmt.setString(1, dni);
                            stmt.setString(2, fecha);
                            ResultSet rs = stmt.executeQuery();

                            if (rs.next()) {
                                StringBuilder info = new StringBuilder();
                                int colCount = rs.getMetaData().getColumnCount();
                                for (int i = 1; i <= colCount; i++) {
                                    String colName = rs.getMetaData().getColumnName(i);
                                    String value = rs.getString(i);
                                    info.append(colName).append(": ").append(value).append("\n");
                                }
                                JTextArea textArea = new JTextArea(info.toString());
                                textArea.setLineWrap(true);
                                textArea.setWrapStyleWord(true);
                                textArea.setEditable(false);

                                JScrollPane scrollPane = new JScrollPane(textArea);
                                scrollPane.setPreferredSize(new Dimension(500, 300));

                                JOptionPane.showMessageDialog(null, scrollPane, "Registro completo", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(null, "No se encontró el registro.", "Error", JOptionPane.ERROR_MESSAGE);
                            }

                            rs.close();
                            stmt.close();
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        });

        frame.getContentPane().add(panel);
        frame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ArrayList<String> usuarios = new ArrayList<>();
        String query;
        boolean isDni = true;
        boolean isAll = false;
        String keyword = searchField.getText().trim().toLowerCase();
        listModel.clear();

        if (keyword.isEmpty()) return;


        if(keyword.equals("*")){
            query = "SELECT nombre, apellido, fecha, dni FROM users";
            isAll = true;
        }else{
            for(int i=0; i<keyword.length(); i++){
                if(Character.isDigit(keyword.charAt(i))){

                }else{
                    isDni = false;
                    break;
                }
            }

            if(isDni){
                query = "SELECT nombre, apellido, fecha, dni FROM users WHERE dni = ?";
            }else{
                query = "SELECT nombre, apellido, fecha, dni FROM users WHERE apellido = ?";
            }
        }

        
        
        //hacer consulta a la base de datos en funcion de los datos que
        //el usuario ingrese en el campo de texto, luego, con los datos de esa consulta
        //juntarlos a un arreglo o lista de tipo String, con espacios y luego addElement a cada uno. 

        //consulta y almacen:
        try{
            
            PreparedStatement stmt = conn.prepareStatement(query);
            if(!isAll) stmt.setString(1, keyword);
            ResultSet rs = stmt.executeQuery();

            int columnCount = rs.getMetaData().getColumnCount();

            while (rs.next()) {
                StringBuilder rowData = new StringBuilder();

                for (int i = 1; i <= columnCount; i++) {//pasa cada columna del usuario en el stringbuilder
                    rowData.append(rs.getString(i));    //lo separa con espacios y por ultimo lo agrega a la lista
                                                        //luego se pasa al siguiente usuario a repetir lo anterior
                    if (i < columnCount) {
                        rowData.append(" ");
                    }
                }

                usuarios.add(rowData.toString());
            }

            rs.close();
            stmt.close();
        }catch(SQLException ex){
            ex.printStackTrace();
        }

        //acciones, agregar elementos de query a listModel:

        for (String usuario : usuarios) {
            listModel.addElement(usuario);
        }

        if (listModel.isEmpty()) {
            listModel.addElement("No se encontraron resultados para: " + keyword);
        }
    }
}
