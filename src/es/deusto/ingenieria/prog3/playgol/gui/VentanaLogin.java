package es.deusto.ingenieria.prog3.playgol.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import es.deusto.ingenieria.prog3.playgol.db.UsuarioDAO;
import es.deusto.ingenieria.prog3.playgol.domain.Usuario;

public class VentanaLogin extends JFrame {

	private static final long serialVersionUID = 1L;

	private JTextField txtUsuario;
	private JPasswordField txtContrasena;

	private UsuarioDAO usuarioDAO;

	public VentanaLogin() {

		usuarioDAO = new UsuarioDAO();

		setTitle("PlayGol - Inicio de sesión");
		setSize(400, 250);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));

		JLabel lblTitulo = new JLabel("Bienvenido a PlayGol", JLabel.CENTER);

		JPanel panelDatos = new JPanel(new GridLayout(2, 2, 10, 10));

		panelDatos.add(new JLabel("Usuario:"));

		txtUsuario = new JTextField();
		panelDatos.add(txtUsuario);

		panelDatos.add(new JLabel("Contraseña:"));

		txtContrasena = new JPasswordField();
		panelDatos.add(txtContrasena);

		JButton btnEntrar = new JButton("Entrar");
		JButton btnSalir = new JButton("Salir");

		JPanel panelBotones = new JPanel();

		panelBotones.add(btnEntrar);
		panelBotones.add(btnSalir);

		panelPrincipal.add(lblTitulo, BorderLayout.NORTH);
		panelPrincipal.add(panelDatos, BorderLayout.CENTER);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		add(panelPrincipal);

		// Evento del botón Entrar
		btnEntrar.addActionListener(e -> comprobarLogin());

		// Evento del botón Salir
		btnSalir.addActionListener(e -> System.exit(0));

		// Enter en contraseña inicia sesión
		txtContrasena.addActionListener(e -> comprobarLogin());

		// Enter en usuario pasa a contraseña
		txtUsuario.addActionListener(e -> txtContrasena.requestFocus());
	}

	private void comprobarLogin() {

		String nombreUsuario = txtUsuario.getText().trim();

		String contrasena = new String(txtContrasena.getPassword());

		if (nombreUsuario.isEmpty() || contrasena.isEmpty()) {

			JOptionPane.showMessageDialog(this, "Introduce el usuario y la contraseña.", "Datos incompletos",
					JOptionPane.WARNING_MESSAGE);

			return;
		}

		// Comprobar credenciales en SQLite
		Usuario usuario = usuarioDAO.validarLogin(nombreUsuario, contrasena);

		if (usuario != null) {

			JOptionPane.showMessageDialog(this, "Bienvenido, " + usuario.getNombre() + ".");

			VentanaPrincipal ventana = new VentanaPrincipal();

			ventana.setVisible(true);

			dispose();

		} else {

			JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Error de acceso",
					JOptionPane.ERROR_MESSAGE);

			txtContrasena.setText("");
			txtContrasena.requestFocus();
		}
	}
}
