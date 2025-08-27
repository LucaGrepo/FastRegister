package com.example;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.sql.Connection;
import java.sql.PreparedStatement;

import java.sql.ResultSet;
import java.sql.Statement;

import javax.swing.*;
import java.awt.*;

//Clase para FastRegister, sera una ventana que aparezca al apretar "agregarRegistro".
//su funcion sera agregar el registro y almacenarlo a la DB.


public class AgregarR implements ActionListener{
    //empezamos declarando los objetos necesarios del paquete swing.

    private final JFrame frame;
    JPanel panel;
    JPanel panel2;
    JButton aceptarB;

    JLabel nomL;
    JLabel apeL;
    JLabel dniL;
    JLabel fecL;
    JLabel desL;

    JScrollPane descripcionScroll;

    JTextField nombreF;
    JTextField apellidoF;
    JTextField dniF;
    JTextField fechaF;

    JTextArea descripcionA;
    JTextField descripcionF;

    private Connection conn; //obj conexion para poder realizar lo correspondiente.

    AgregarR(Connection conn){
        this.conn = conn; //"extraemos" la conexion original del parametro de nuestro contructor

        //proseguimos definiendo cada caracteristica, ventana y paneles necesarios.
        frame = new JFrame("AgregarR");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(450, 700);
        frame.setLayout(null);

        nomL = new JLabel("Nombre");
        apeL = new JLabel("Apellido");
        dniL = new JLabel("DNI");
        fecL = new JLabel("Fecha (año/mes/dia)");
        desL = new JLabel("Descripcion");

        nombreF = new JTextField();
        apellidoF = new JTextField();
        dniF = new JTextField();
        fechaF = new JTextField();
        descripcionF = new JTextField();

        descripcionA = new JTextArea();
        descripcionA.setLineWrap(true);
        descripcionA.setWrapStyleWord(true);

        descripcionScroll = new JScrollPane(descripcionA);
        descripcionScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        aceptarB = new JButton("Aceptar");
        aceptarB.addActionListener(this);
        aceptarB.setFocusable(false);

        panel = new JPanel();
        panel.setBounds(20,20,400,100);
        panel.setLayout(new GridLayout(2,2,10,50));
        panel.setBackground((Color.LIGHT_GRAY));

        panel.add(nomL);
        panel.add(nombreF);
        panel.add(apeL);
        panel.add(apellidoF);
        panel.add(dniL);
        panel.add(dniF);
        panel.add(fecL);
        panel.add(fechaF);

        panel2 = new JPanel();
        panel2.setLayout(new BoxLayout(panel2, BoxLayout.Y_AXIS));
        panel2.setBackground((Color.LIGHT_GRAY));
        panel2.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel2.setBounds(20,130,400,500);

        desL.setAlignmentX(Component.LEFT_ALIGNMENT);
        descripcionF.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel2.add(desL);
        panel2.add(Box.createRigidArea(new Dimension(0, 5)));
        panel2.add(descripcionScroll);
        panel2.add(aceptarB);

        frame.add(panel); //agregamos los paneles construidos al frame (ventana) y lo hacemos visible
        frame.add(panel2);
        frame.setVisible(true);
    }

    @Override //esto es una annotation que se usa para indicar al compilador que el metodo debajo es un override de, en nuestro caso, un metodo de la interface implementada. 
    public void actionPerformed(ActionEvent e){ //funcion venida de implementar la interface ActionListener, para manejar los eventos
        if(e.getSource()==aceptarB){
            try { //se procesan los datos en cada campo de texto y se prepara el statement para agregar los datos a una fila mas en la tabla
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, nombre TEXT, apellido TEXT, dni TEXT, fecha TEXT, descripcion TEXT)");

            String insertSQL = "INSERT INTO users (nombre, apellido, dni, fecha, descripcion) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);

            pstmt.setString(1, nombreF.getText());
            pstmt.setString(2, apellidoF.getText());
            pstmt.setString(3, dniF.getText());
            pstmt.setString(4, fechaF.getText());
            pstmt.setString(5, descripcionA.getText());

            pstmt.executeUpdate();

            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            while (rs.next()) { //se muestran todos los IDs de registros en la db, ademas para corroborar la creacion del nuevo registro
                System.out.println(rs.getInt("id") + ": " + rs.getString("nombre"));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
            
        }
    }
}
