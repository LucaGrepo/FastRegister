package com.example;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

//implementar el ActionListener

public class FastRegister implements ActionListener{
    //declaracion de las variables y objetos que necesitamos

    JFrame frame;
    JPanel panel;
    JPanel fieldPanel;
    JButton agregarB;
    JButton modificarB;
    JButton consultarB;
    JButton eliminarB;
    JLabel nroRegistros;

    private Connection conn;

    FastRegister(Connection conn){
        this.conn = conn;

        nroRegistros = new JLabel("Cantidad de registros actual: "+cantRegistros());

        frame = new JFrame("FaztRegister");
        frame.setSize(600, 400);
        frame.setLayout(null);

        //botones...

        agregarB = new JButton("AgregarRegistro");
        agregarB.addActionListener(this);
        agregarB.setFocusable(false);

        modificarB = new JButton("ModificarRegistro");
        modificarB.addActionListener(this);
        modificarB.setFocusable(false);

        consultarB = new JButton("ConsultarRegistro");
        consultarB.addActionListener(this);
        consultarB.setFocusable(false);

        eliminarB = new JButton("EliminarRegistro");
        eliminarB.addActionListener(this);
        eliminarB.setFocusable(false);

        //configuramos el panel

        fieldPanel = new JPanel();
        fieldPanel.setBounds(40, 20, 200, 25);
        fieldPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        fieldPanel.setBackground(Color.LIGHT_GRAY);

        panel = new JPanel();
        panel.setBounds(40,150,500,200);
        panel.setLayout(new GridLayout(2,2,20,20));
        panel.setBackground((Color.LIGHT_GRAY));

        //agregamos los botones al panel

        fieldPanel.add(nroRegistros);

        panel.add(agregarB);
        panel.add(modificarB);
        panel.add(consultarB);
        panel.add(eliminarB);

        frame.add(fieldPanel);
        frame.add(panel);
        frame.setVisible(true);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                try {
                    if (conn != null && !conn.isClosed()) {
                        conn.close();
                        System.out.println("Connection closed.");
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e){ //funcion donde se toma las acciones (botones)
        //make each button initiate a new window with corresponded action

        if(e.getSource() == agregarB){
            new AgregarR(conn);
        }
        if(e.getSource() == modificarB){
            //ModificarR mod = new ModificarB(conn);
        }
        if(e.getSource() == consultarB){
            new ConsultarR(conn);
        }
        if(e.getSource() == eliminarB){
            new EliminarR(conn);
        }
    }

    public int cantRegistros(){ //funcion simple para hacer una consulta que nos devuelva la cant de regitros actual.
        int result = 0;

        try{
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT count() FROM users");

            while (rs.next()) {
                result = rs.getInt(1);
            }

            rs.close();
            stmt.close();
        }catch(SQLException ex){
            ex.printStackTrace();
        }

        return result;
    }
}