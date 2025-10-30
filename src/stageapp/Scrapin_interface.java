package stageapp;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JSeparator;
import java.awt.Color;
import javax.swing.SwingConstants;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Scrapin_interface extends JFrame {

	private JPanel contentPane;
	static int stop = 0;
	static int stop1 = 0;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Scrapin_interface frame = new Scrapin_interface();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Scrapin_interface() {
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 721, 262);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);

		JSeparator separator = new JSeparator();
		separator.setForeground(Color.BLACK);
		separator.setOrientation(SwingConstants.VERTICAL);
		separator.setBounds(363, 0, 7, 366);
		contentPane.add(separator);

		JLabel lblNewLabel = new JLabel("Scarping les donnees");
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblNewLabel.setBounds(107, 42, 158, 20);
		contentPane.add(lblNewLabel);

		JLabel lblUpdate = new JLabel("Update");
		lblUpdate.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblUpdate.setBounds(524, 42, 97, 21);
		contentPane.add(lblUpdate);

		JButton btnNewButton = new JButton("");
		btnNewButton.setEnabled(false);
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				btnNewButton.setEnabled(false);

				stop = 1;

			}
		});
		btnNewButton.setIcon(new ImageIcon(Scrapin_interface.class.getResource("/stageapp/images/stop-button.png")));
		btnNewButton.setBounds(205, 102, 51, 30);
		btnNewButton.setBackground(null); // Set the background to null
		btnNewButton.setOpaque(false); // Set opaque to false
		btnNewButton.setContentAreaFilled(false);
		btnNewButton.setBorderPainted(false); // Remove the border
		btnNewButton.setFocusPainted(false);
		contentPane.add(btnNewButton);

		JButton btnNewButton_1 = new JButton("");
		btnNewButton_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				btnNewButton_1.setEnabled(false);
				btnNewButton.setEnabled(true);

				ScrapingFunctions SC = new ScrapingFunctions();

				Thread thread = new Thread(new Runnable() {
					public void run() {

						try {
							SC.insererDomainesDansTable(SC.GET_All_Domaine("https://www.marocannuaire.org/"));
							SC.insertVillesToDatabase("https://www.marocannuaire.org/");
							SC.insertActivite(
									SC.GET_All_Activities(SC.GET_All_Domaine_Url("https://www.marocannuaire.org/")));
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

						try {

							SC.delete_entreprise();

							for (String activite : SC
									.GET_All_Activities(SC.GET_All_Domaine_Url("https://www.marocannuaire.org/"))) {
								System.out.println("activité ======>" + activite);
								try {
									SC.insertEntreprises(SC.GET_All_Entreprises_Infos(activite));
								} catch (InterruptedException e1) {
									// TODO Auto-generated catch block
									e1.printStackTrace();
								}
								if (stop != 0) {

									stop = 0;
									btnNewButton_1.setEnabled(true);
									break;
								}
							}
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}

					}
				});
				thread.start();

			}
		});
		btnNewButton_1.setIcon(new ImageIcon(Scrapin_interface.class.getResource("/stageapp/images/video.png")));
		btnNewButton_1.setBounds(123, 102, 29, 30);
		btnNewButton_1.setBackground(null); // Set the background to null
		btnNewButton_1.setOpaque(false); // Set opaque to false
		btnNewButton_1.setContentAreaFilled(false);
		btnNewButton_1.setBorderPainted(false); // Remove the border
		btnNewButton_1.setFocusPainted(false);
		contentPane.add(btnNewButton_1);

		JButton btnNewButton_2 = new JButton("");
		
		JLabel lblNewLabel_1 = new JLabel("demarer");
		lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblNewLabel_1.setBounds(117, 143, 51, 14);
		contentPane.add(lblNewLabel_1);

		JLabel lblNewLabel_1_1 = new JLabel("stop");
		lblNewLabel_1_1.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblNewLabel_1_1.setBounds(222, 143, 29, 14);
		contentPane.add(lblNewLabel_1_1);

		JButton btnNewButton_1_1 = new JButton("");
		btnNewButton_1_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				
				btnNewButton_1_1.setEnabled(false);
				btnNewButton_2.setEnabled(true);
				
				scrape_fun sc = new scrape_fun();

				Thread thread = new Thread(new Runnable() {
					public void run() {

						try {
							for (String activite : sc
									.GET_All_Activities(sc.GET_All_Domaine_Url("https://www.marocannuaire.org/"))) {
								System.out.println("activité ======>" + activite);
								sc.insertEntreprises(sc.GET_All_Entreprises_Infos(activite));
								
								
								
								if (stop1 != 0) {

									stop1 = 0;
									btnNewButton_1_1.setEnabled(true);
									break;
								}
							}
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}

					}
				});
				thread.start();

			}
		});
		btnNewButton_1_1.setIcon(new ImageIcon(Scrapin_interface.class.getResource("/stageapp/images/video.png")));
		btnNewButton_1_1.setOpaque(false);
		btnNewButton_1_1.setFocusPainted(false);
		btnNewButton_1_1.setContentAreaFilled(false);
		btnNewButton_1_1.setBorderPainted(false);
		btnNewButton_1_1.setBackground((Color) null);
		btnNewButton_1_1.setBounds(501, 102, 29, 30);
		contentPane.add(btnNewButton_1_1);

		JLabel lblNewLabel_1_2 = new JLabel("demarer");
		lblNewLabel_1_2.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblNewLabel_1_2.setBounds(495, 143, 51, 14);
		contentPane.add(lblNewLabel_1_2);
		
		
		btnNewButton_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				
				btnNewButton_2.setEnabled(false);
				stop1 = 1;
				
			}
		});
		btnNewButton_2.setIcon(new ImageIcon(Scrapin_interface.class.getResource("/stageapp/images/stop-button.png")));
		btnNewButton_2.setOpaque(false);
		btnNewButton_2.setFocusPainted(false);
		btnNewButton_2.setEnabled(false);
		btnNewButton_2.setContentAreaFilled(false);
		btnNewButton_2.setBorderPainted(false);
		btnNewButton_2.setBackground((Color) null);
		btnNewButton_2.setBounds(578, 102, 51, 30);
		contentPane.add(btnNewButton_2);
		
		JLabel lblNewLabel_1_1_1 = new JLabel("stop");
		lblNewLabel_1_1_1.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblNewLabel_1_1_1.setBounds(595, 143, 29, 14);
		contentPane.add(lblNewLabel_1_1_1);
	}
}
