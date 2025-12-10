package br.edu.cs.poo.ac.ordem.telas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.time.LocalDate;

import br.edu.cs.poo.ac.ordem.entidades.*;
import br.edu.cs.poo.ac.ordem.mediators.*;
import br.edu.cs.poo.ac.utils.StringUtils;

@SuppressWarnings("serial")
public class TelaOrdemServico extends JFrame {

    private JPanel contentPane;
    private JTextField txtNumeroOS;
    private JTextField txtCpfCnpj;
    private JTextField txtSerialEquipamento;
    private JComboBox<TipoOrdem> cbTipoOrdem;
    private JComboBox<Dificuldade> cbDificuldade;
    private JLabel lblMensagem;

    private OrdemServicoMediator ordemMediator = OrdemServicoMediator.getInstancia();
    private ClienteMediator clienteMediator = ClienteMediator.getInstancia();
    private EquipamentoMediator equipMediator = EquipamentoMediator.getInstancia();

    public TelaOrdemServico() {
        setTitle("Cadastro de Ordem de Serviço");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 520, 330);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(8, 8, 8, 8));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNumeroOS = new JLabel("Número da OS:");
        lblNumeroOS.setBounds(10, 20, 100, 20);
        contentPane.add(lblNumeroOS);

        txtNumeroOS = new JTextField();
        txtNumeroOS.setBounds(120, 20, 350, 20);
        contentPane.add(txtNumeroOS);

        JLabel lblCpf = new JLabel("CPF/CNPJ Cliente:");
        lblCpf.setBounds(10, 60, 120, 20);
        contentPane.add(lblCpf);

        txtCpfCnpj = new JTextField();
        txtCpfCnpj.setBounds(120, 60, 150, 20);
        contentPane.add(txtCpfCnpj);

        JButton btnBuscarCliente = new JButton("Buscar");
        btnBuscarCliente.setBounds(280, 60, 90, 20);
        contentPane.add(btnBuscarCliente);

        JLabel lblSerial = new JLabel("Serial Equip.:");
        lblSerial.setBounds(10, 100, 120, 20);
        contentPane.add(lblSerial);

        txtSerialEquipamento = new JTextField();
        txtSerialEquipamento.setBounds(120, 100, 150, 20);
        contentPane.add(txtSerialEquipamento);

        JButton btnBuscarEquip = new JButton("Buscar");
        btnBuscarEquip.setBounds(280, 100, 90, 20);
        contentPane.add(btnBuscarEquip);

        JLabel lblTipo = new JLabel("Tipo OS:");
        lblTipo.setBounds(10, 140, 120, 20);
        contentPane.add(lblTipo);

        cbTipoOrdem = new JComboBox<>(TipoOrdem.values());
        cbTipoOrdem.setBounds(120, 140, 150, 20);
        contentPane.add(cbTipoOrdem);

        JLabel lblDificuldade = new JLabel("Dificuldade:");
        lblDificuldade.setBounds(10, 180, 120, 20);
        contentPane.add(lblDificuldade);

        cbDificuldade = new JComboBox<>(Dificuldade.values());
        cbDificuldade.setBounds(120, 180, 150, 20);
        contentPane.add(cbDificuldade);

        JButton btnIncluir = new JButton("Incluir");
        btnIncluir.setBounds(20, 230, 100, 30);
        contentPane.add(btnIncluir);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(130, 230, 100, 30);
        contentPane.add(btnCancelar);

        JButton btnFechar = new JButton("Fechar OS");
        btnFechar.setBounds(240, 230, 100, 30);
        contentPane.add(btnFechar);

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setBounds(350, 230, 100, 30);
        contentPane.add(btnLimpar);

        lblMensagem = new JLabel("");
        lblMensagem.setBounds(10, 270, 480, 20);
        contentPane.add(lblMensagem);

        // ==================== EVENTOS ==================== //

        btnIncluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                incluir();
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cancelar();
            }
        });

        btnFechar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                fechar();
            }
        });

        btnBuscarCliente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                buscarCliente();
            }
        });

        btnBuscarEquip.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                buscarEquipamento();
            }
        });

        btnLimpar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limparCampos();
            }
        });
    }

    // ==================== MÉTODOS ==================== //

    private void incluir() {
        try {
            String numero = txtNumeroOS.getText();
            String cpf = txtCpfCnpj.getText();
            String idSerial = txtSerialEquipamento.getText();

            Cliente cli = clienteMediator.buscar(cpf);
            if(cli == null) {
                lblMensagem.setText("Cliente não encontrado!");
                return;
            }

            Equipamento eq = equipMediator.buscarDesktop(idSerial);
            if(eq == null) eq = equipMediator.buscarNotebook(idSerial);
            if(eq == null) {
                lblMensagem.setText("Equipamento não encontrado!");
                return;
            }

            OrdemServico os = new OrdemServico(numero, cli, eq,
                    (TipoOrdem) cbTipoOrdem.getSelectedItem(),
                    (Dificuldade) cbDificuldade.getSelectedItem(),
                    StatusOrdem.ABERTA,
                    LocalDate.now(), null);

            ResultadoMediator res = ordemMediator.incluir(os);

            if(res.isSucesso()) {
                lblMensagem.setText("Incluído com sucesso!");
            } else {
                lblMensagem.setText(res.getMensagem());
            }

        } catch (Exception ex) {
            lblMensagem.setText("Erro: " + ex.getMessage());
        }
    }

    private void cancelar() {
        String numero = txtNumeroOS.getText();
        ResultadoMediator res = ordemMediator.cancelar(numero);
        lblMensagem.setText(res.getMensagem());
    }

    private void fechar() {
        String numero = txtNumeroOS.getText();
        ResultadoMediator res = ordemMediator.fechar(numero, true, "Fechado via tela");
        lblMensagem.setText(res.getMensagem());
    }

    private void buscarCliente() {
        Cliente cli = clienteMediator.buscar(txtCpfCnpj.getText());
        lblMensagem.setText(cli != null ? "Cliente encontrado!" : "Cliente não existe!");
    }

    private void buscarEquipamento() {
        Equipamento eq = equipMediator.buscarDesktop(txtSerialEquipamento.getText());
        if(eq == null) eq = equipMediator.buscarNotebook(txtSerialEquipamento.getText());
        lblMensagem.setText(eq != null ? "Equipamento encontrado!" : "Equipamento não existe!");
    }

    private void limparCampos() {
        txtNumeroOS.setText("");
        txtCpfCnpj.setText("");
        txtSerialEquipamento.setText("");
        cbTipoOrdem.setSelectedIndex(0);
        cbDificuldade.setSelectedIndex(0);
        lblMensagem.setText("");
    }
}
