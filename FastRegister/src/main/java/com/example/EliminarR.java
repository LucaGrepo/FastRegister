package com.example;

//permitira elminar los registros al doble click desde la lista.
//un reciclaje de la clase ConsultarR.

import java.util.ArrayList;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EliminarR implements ActionListener {

    long DNIHolder = 0;
    private final JTextField searchField;
    private final DefaultListModel<String> listModel;
    private final JList<String> resultList;

    private Connection conn;

    public EliminarR(Connection conn) {
        this.conn = conn;

        JFrame frame = new JFrame("Eliminar");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 200);
        frame.setLocationRelativeTo(null); // Center on screen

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
                if (e.getClickCount() == 2) {
                    int index = resultList.locationToIndex(e.getPoint());
                    
                    if (index >= 0) {
                        String selected = listModel.getElementAt(index);
                        String[] parts = selected.split(" ");
                        if (parts.length < 4) return;

                        String fecha = parts[parts.length - 2];
                        String dni = parts[parts.length - 1];

                        try {
                            String query = "DELETE FROM users WHERE dni = ? AND fecha = ?"; //en vez de SELECT, usamos DELETE.
                            PreparedStatement stmt = conn.prepareStatement(query);
                            stmt.setString(1, dni);
                            stmt.setString(2, fecha);
                            
                            int rowsAffected = stmt.executeUpdate();

                            if (rowsAffected > 0) {
                                JOptionPane.showMessageDialog(null, "Registro eliminado correctamente.");
                            } else {
                                JOptionPane.showMessageDialog(null, "No se encontró el registro o dicho registro ya se elimino.");
                            }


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

        try{
            
            PreparedStatement stmt = conn.prepareStatement(query);
            if(!isAll) stmt.setString(1, keyword);
            ResultSet rs = stmt.executeQuery();

            int columnCount = rs.getMetaData().getColumnCount();

            while (rs.next()) {
                StringBuilder rowData = new StringBuilder();

                for (int i = 1; i <= columnCount; i++) {
                    rowData.append(rs.getString(i));    
                                                        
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

        for (String usuario : usuarios) {
            listModel.addElement(usuario);
        }

        if (listModel.isEmpty()) {
            listModel.addElement("No se encontraron resultados para: " + keyword);
        }
    }
}
