package view;

import model.Contato;
import repository.AgendaTelefonica;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.regex.Pattern;

import static view.Estilos.*;

/*
Classe principal da interface gráfica da Agenda Telefônica:
Atua como a View principal e o Controller da aplicação, gerenciando os eventos,
renderização dos componentes customizados e as chamadas de negócio ao repositório
 */
public class AgendaTeste extends JFrame {

    // Validador de e-mail
    private static final Pattern REGEX_EMAIL =
            Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$");

    // Componentes estruturais da interface
    private JTextField campoBusca;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    // Estado dinâmico do texto central da tabela informativa
    private String mensagemTabelaVazia = "Nenhum contato salvo";

    // Instância do repositório para comunicação com a camada de persistência
    private AgendaTelefonica agenda = new AgendaTelefonica();

    // Construtor da janela principal
    public AgendaTeste() {
        // Configurações básicas da janela
        carregarFontes();
        ImageIcon icone = new ImageIcon(
                getClass().getResource("/Icon.png")
        );
        setIconImage(icone.getImage());
        setTitle("Agenda Telefônica");
        setSize(900, 620);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Estrutura de Layout principal
        getContentPane().setBackground(BG);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(construirHeader(), BorderLayout.NORTH);
        getContentPane().add(construirConteudo(), BorderLayout.CENTER);

        // Sincronização inicial com o banco de dados
        carregarTabela();

        // Transfere o foco inicial para fora dos inputs (limpa foco padrão)
        SwingUtilities.invokeLater(() -> getContentPane().requestFocusInWindow());
        setVisible(true);
    }

    // Header da aplicação contendo o título do sistema
    private JPanel construirHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)
        ));
        JLabel titulo = new JLabel("Agenda Telefônica");
        titulo.setFont(FONT_BOLD.deriveFont(Font.BOLD, 18f));
        titulo.setForeground(TEXT_PRIMARY);
        header.add(titulo, BorderLayout.WEST);
        return header;
    }

    // Container principal de conteúdo, agrupando as seções de busca e listagem
    private JPanel construirConteudo() {
        JPanel conteudo = new JPanel(new BorderLayout(0, 20));
        conteudo.setOpaque(false);
        conteudo.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        conteudo.add(construirSecaoBusca(), BorderLayout.NORTH);
        conteudo.add(construirSecaoLista(), BorderLayout.CENTER);

        // Remove a seleção da tabela ao clicar em qualquer espaço vazio do painel
        conteudo.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                tabela.clearSelection();
                conteudo.requestFocusInWindow();
            }
        });
        return conteudo;
    }

    // Seção de busca: constrói o painel de pesquisa e vincula ouvintes de eventos para busca reativa (tempo real)
    private JPanel construirSecaoBusca() {
        JPanel secao = new JPanel(new BorderLayout(0, 10));
        secao.setOpaque(false);
        secao.add(secaoLabel("Buscar por contato"), BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        campoBusca = criarCampoTexto("Procurar por nome...");
        campoBusca.setPreferredSize(new Dimension(0, 42));
        aplicarLimiteCaracteres(campoBusca, 150);

        // Dispara a busca no banco a cada caractere inserido ou removido
        campoBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                buscarContato();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                buscarContato();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                buscarContato();
            }
        });

        JButton btnLimpar = criarBotao("Limpar busca", BTN_NEUTRAL, TEXT_PRIMARY);
        btnLimpar.setPreferredSize(new Dimension(145, 42));
        btnLimpar.addActionListener(e -> {
            campoBusca.setText("");
            carregarTabela();
            campoBusca.repaint();
        });

        JPanel botoes = new JPanel(new GridLayout(1, 1, 8, 0));
        botoes.setOpaque(false);
        botoes.add(btnLimpar);

        row.add(campoBusca, BorderLayout.CENTER);
        row.add(botoes, BorderLayout.EAST);
        secao.add(row, BorderLayout.CENTER);
        return secao;
    }

    // Seção de lista: constrói e estiliza a tabela de contatos e os botões principais de ação do CRUD
    private JPanel construirSecaoLista() {
        JPanel secao = new JPanel(new BorderLayout(0, 14));
        secao.setOpaque(false);
        secao.add(secaoLabel("Lista de Contatos"), BorderLayout.NORTH);

        // Botões de ação correspondentes ao CRUD
        JButton btnNovo = criarBotao("Novo contato", COLOR_GREEN, Color.WHITE);
        JButton btnEditar = criarBotao("Editar", COLOR_BLUE, Color.WHITE);
        JButton btnDeletar = criarBotao("Deletar", COLOR_RED, Color.WHITE);

        btnNovo.setPreferredSize(new Dimension(150, 44));
        btnEditar.setPreferredSize(new Dimension(120, 44));
        btnDeletar.setPreferredSize(new Dimension(120, 44));

        btnNovo.setToolTipText("Adicionar um novo contato");
        btnEditar.setToolTipText("Editar contato selecionado");
        btnDeletar.setToolTipText("Deletar contato selecionado");

        btnNovo.addActionListener(e -> abrirModalNovo());
        btnEditar.addActionListener(e -> abrirModalEditar());
        btnDeletar.addActionListener(e -> abrirModalDeletar());

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        painelBotoes.setOpaque(false);
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnDeletar);

        // Definição do modelo de dados bloqueando a edição direta nas células
        String[] colunas = {"ID", "NOME", "TELEFONE", "EMAIL"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        // Instanciação e customização estética da JTable
        tabela = new JTable(modeloTabela) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Renderiza mensagem no centro caso a lista esteja vazia
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(FONT_BOLD.deriveFont(16f));
                    g2.setColor(TEXT_MUTED);
                    FontMetrics fm = g2.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(mensagemTabelaVazia)) / 2;
                    int y = getHeight() / 2;
                    g2.drawString(mensagemTabelaVazia, x, y);
                    g2.dispose();
                }
            }

            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                boolean sel = isRowSelected(row);
                // Aplica efeito de cores alternadas ou cor de seleção suave
                c.setBackground(sel
                        ? new Color(48, 128, 238, 40)
                        : (row % 2 == 0 ? PANEL_BG : ROW_ALT));
                c.setForeground(TEXT_PRIMARY);
                if (c instanceof JLabel) ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        };

        tabela.setFont(FONT_REGULAR);
        tabela.setRowHeight(42);
        tabela.setShowHorizontalLines(true);
        tabela.setShowVerticalLines(false);
        tabela.setGridColor(BORDER_COLOR);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setBackground(PANEL_BG);
        tabela.setForeground(TEXT_PRIMARY);
        tabela.setFillsViewportHeight(true);

        // Ocultação da coluna ID (mantida no modelo para referência nas edições/exclusões)
        tabela.getColumnModel().getColumn(0).setMinWidth(0);
        tabela.getColumnModel().getColumn(0).setMaxWidth(0);
        tabela.getColumnModel().getColumn(0).setWidth(0);
        tabela.getColumnModel().getColumn(0).setResizable(false);

        // Customização visual do Header da Tabela
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                                                           boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(JLabel.CENTER);
                setFont(FONT_BOLD.deriveFont(Font.BOLD, 12f));
                setBackground(new Color(245, 247, 251));
                setForeground(TEXT_MUTED);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
                return this;
            }
        };
        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        for (int i = 0; i < tabela.getColumnCount(); i++)
            tabela.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);

        // Limpa seleção se perder o foco e o destino não for um botão de ação
        tabela.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                if (e.getOppositeComponent() instanceof JButton) return;
                tabela.clearSelection();
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(new RoundBorder(10, BORDER_COLOR));
        scroll.getViewport().setBackground(PANEL_BG);

        JPanel meio = new JPanel(new BorderLayout(0, 12));
        meio.setOpaque(false);
        meio.add(painelBotoes, BorderLayout.NORTH);
        meio.add(scroll, BorderLayout.CENTER);
        secao.add(meio, BorderLayout.CENTER);
        return secao;
    }

    // Modal: Novo contato
    private void abrirModalNovo() {
        JDialog modal = criarModal("Novo contato");

        JTextField fNome = criarCampoTexto("Ex.: Frederico Santos");
        JTextField fTelefone = criarCampoTexto("(DD) 9XXXX-XXXX");
        JTextField fEmail = criarCampoTexto("example@email.com");

        aplicarLimiteCaracteres(fNome, 150);
        aplicarMascaraTelefone(fTelefone);
        aplicarLimiteCaracteres(fEmail, 150);

        JButton btnSalvar = criarBotao("Salvar", COLOR_BLUE, Color.WHITE);
        JButton btnCancelar = criarBotao("Cancelar", BTN_NEUTRAL, TEXT_PRIMARY);

        btnSalvar.addActionListener(e -> {
            resetarBorda(fNome);
            resetarBorda(fTelefone);
            resetarBorda(fEmail);

            String nome = fNome.getText().trim();
            String telefone = fTelefone.getText().trim();
            String email = fEmail.getText().trim();
            String telDigitos = telefone.replaceAll("\\D", "");

            // Regras de validação sintática e de negócio
            if (nome.isEmpty()) {
                marcarErro(fNome, modal, "O nome é obrigatório.");
                return;
            }
            if (telDigitos.length() < 3) {
                marcarErro(fTelefone, modal,
                        "O telefone deve ter pelo menos 3 dígitos.");
                return;
            }
            if (telefoneDuplicado(telDigitos, -1)) {
                marcarErro(fTelefone, modal, "Este telefone já está cadastrado.");
                return;
            }
            if (!email.isEmpty() && !REGEX_EMAIL.matcher(email).matches()) {
                marcarErro(fEmail, modal, "Formato de e-mail inválido.");
                return;
            }

            // Persistência e sincronização com a interface
            agenda.adicionarContato(new Contato(nome, telefone, email));
            carregarTabela();
            modal.dispose();
        });
        btnCancelar.addActionListener(e -> modal.dispose());

        montarModal(modal,
                new String[]{"Nome*", "Telefone*", "Email"},
                new JTextField[]{fNome, fTelefone, fEmail},
                btnSalvar, btnCancelar);
        modal.setVisible(true);
    }

    // Modal: Editar contato
    private void abrirModalEditar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            mostrarAviso(this, "Selecione um contato para editar.");
            return;
        }

        // Recuperação dos dados da linha selecionada
        int id = (int) modeloTabela.getValueAt(linha, 0);
        String nome = (String) modeloTabela.getValueAt(linha, 1);
        String telefone = (String) modeloTabela.getValueAt(linha, 2);
        String email = (String) modeloTabela.getValueAt(linha, 3);

        JDialog modal = criarModal("Editar contato");

        JTextField fNome = criarCampoTexto("");
        JTextField fTelefone = criarCampoTexto("");
        JTextField fEmail = criarCampoTexto("");

        aplicarLimiteCaracteres(fNome, 150);
        aplicarMascaraTelefone(fTelefone);
        aplicarLimiteCaracteres(fEmail, 150);

        fNome.setText(nome);
        fTelefone.setText(telefone);
        fEmail.setText(email != null ? email : "");

        JButton btnSalvar = criarBotao("Salvar", COLOR_BLUE, Color.WHITE);
        JButton btnCancelar = criarBotao("Cancelar", BTN_NEUTRAL, TEXT_PRIMARY);

        btnSalvar.addActionListener(e -> {
            resetarBorda(fNome);
            resetarBorda(fTelefone);
            resetarBorda(fEmail);

            String novoNome = fNome.getText().trim();
            String novoTelefone = fTelefone.getText().trim();
            String novoEmail = fEmail.getText().trim();
            String telDigitos = novoTelefone.replaceAll("\\D", "");

            // Validações
            if (novoNome.isEmpty()) {
                marcarErro(fNome, modal, "O nome é obrigatório");
                return;
            }
            if (telDigitos.length() < 3) {
                marcarErro(fTelefone, modal,
                        "O telefone deve ter pelo menos 3 dígitos.");
                return;
            }
            if (telefoneDuplicado(telDigitos, id)) {
                marcarErro(fTelefone, modal, "Este telefone já está cadastrado.");
                return;
            }
            if (!novoEmail.isEmpty() && !REGEX_EMAIL.matcher(novoEmail).matches()) {
                marcarErro(fEmail, modal, "Formato de e-mail inválido.");
                return;
            }

            // Envio das atualizações realizadas
            agenda.atualizarContato(new Contato(id, novoNome, novoTelefone, novoEmail));
            carregarTabela();
            modal.dispose();
        });
        btnCancelar.addActionListener(e -> modal.dispose());

        montarModal(modal,
                new String[]{"Nome*", "Telefone*", "Email"},
                new JTextField[]{fNome, fTelefone, fEmail},
                btnSalvar, btnCancelar);
        modal.setVisible(true);
    }

    // Modal: Deletar contato
    private void abrirModalDeletar() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            mostrarAviso(this, "Selecione um contato para deletar.");
            return;
        }

        String nome = (String) modeloTabela.getValueAt(linha, 1);
        JDialog modal = criarModal("Deletar Contato");
        JPanel root = (JPanel) modal.getContentPane();

        JLabel msg = new JLabel("<html><div style='text-align:center;width:290px'>"
                + "Tem certeza de que deseja deletar (permanentemente) o contato de "
                + "<b>" + nome + "</b>?</div></html>");
        msg.setFont(FONT_REGULAR.deriveFont(14f));
        msg.setForeground(TEXT_PRIMARY);
        msg.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnDeletar = criarBotao("Deletar", COLOR_RED, Color.WHITE);
        JButton btnCancelar = criarBotao("Cancelar", BTN_NEUTRAL, TEXT_PRIMARY);
        btnDeletar.setPreferredSize(new Dimension(140, 44));
        btnCancelar.setPreferredSize(new Dimension(140, 44));

        btnDeletar.addActionListener(e -> {
            agenda.removerContato(nome);
            carregarTabela();
            modal.dispose();
        });
        btnCancelar.addActionListener(e -> modal.dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botoes.setOpaque(false);
        botoes.add(btnDeletar);
        botoes.add(btnCancelar);

        root.add(msg, BorderLayout.CENTER);
        root.add(botoes, BorderLayout.SOUTH);
        modal.pack();
        modal.setMinimumSize(new Dimension(380, 0));
        modal.setLocationRelativeTo(this);
        modal.setVisible(true);
    }

    // Helpers para a instanciação de caixas de diálogo modais centralizadas
    private JDialog criarModal(String titulo) {
        JDialog modal = new JDialog(this, titulo, true);
        modal.setResizable(false);
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(PANEL_BG);
        root.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        root.setFocusable(true);
        root.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                root.requestFocusInWindow();
            }
        });
        modal.setContentPane(root);
        return modal;
    }

    // Organiza estruturalmente os campos de texto e labels obrigatórios dentro do modal de formulário
    private void montarModal(JDialog modal, String[] labels,
                             JTextField[] campos, JButton btnSalvar, JButton btnCancelar) {

        JPanel root = (JPanel) modal.getContentPane();
        JPanel form = new JPanel(new GridLayout(labels.length, 1, 0, 16));
        form.setOpaque(false);

        for (int i = 0; i < labels.length; i++) {
            JPanel bloco = new JPanel(new BorderLayout(0, 6));
            bloco.setOpaque(false);

            JPanel lRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            lRow.setOpaque(false);
            JLabel lbl = new JLabel(labels[i].replace("*", ""));
            lbl.setFont(FONT_BOLD);
            lbl.setForeground(TEXT_PRIMARY);
            lRow.add(lbl);
            if (labels[i].endsWith("*")) {
                JLabel ast = new JLabel(" *");
                ast.setFont(FONT_BOLD);
                ast.setForeground(COLOR_RED);
                lRow.add(ast);
            }

            campos[i].setPreferredSize(new Dimension(320, 44));
            bloco.add(lRow, BorderLayout.NORTH);
            bloco.add(campos[i], BorderLayout.CENTER);
            form.add(bloco);
        }

        btnSalvar.setPreferredSize(new Dimension(140, 44));
        btnCancelar.setPreferredSize(new Dimension(140, 44));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botoes.setOpaque(false);
        botoes.add(btnSalvar);
        botoes.add(btnCancelar);

        root.add(form, BorderLayout.CENTER);
        root.add(botoes, BorderLayout.SOUTH);
        modal.pack();
        modal.setLocationRelativeTo(this);
    }

    // Verificador de telefone: verifica se o telefone informado já existe no modelo da tabela
    private boolean telefoneDuplicado(String telDigitos, int idIgnorar) {
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            int idLinha = (int) modeloTabela.getValueAt(i, 0);
            String tel = (String) modeloTabela.getValueAt(i, 2);
            if (tel.replaceAll("\\D", "").equals(telDigitos) && idLinha != idIgnorar)
                return true;
        }
        return false;
    }

    // Utilitário: Destaca visualmente o campo que causou um erro com uma borda vermelha e exibe um alerta de texto
    private void marcarErro(JTextField campo, Component pai, String msg) {
        campo.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(8, BORDER_ERROR),
                BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        campo.repaint();
        mostrarAviso(pai, msg);
        campo.requestFocusInWindow();
    }

    // Utilitário: Restaura a coloração padrão da borda de um campo de texto após correções
    private void resetarBorda(JTextField campo) {
        campo.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(8, BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
    }

    // Utilitário: injeta filtros de documento para limitar estritamente a quantidade máxima de caracteres em um JTextField
    private void aplicarLimiteCaracteres(JTextField campo, int limite) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(
                new DocumentFilter() {
                    public void insertString(FilterBypass fb, int off, String str,
                                             AttributeSet a) throws BadLocationException {
                        if (str != null && fb.getDocument().getLength() + str.length() <= limite)
                            super.insertString(fb, off, str, a);
                    }

                    public void replace(FilterBypass fb, int off, int len, String str,
                                        AttributeSet a) throws BadLocationException {
                        if (str != null) {
                            int novo = fb.getDocument().getLength() - len + str.length();
                            if (novo <= limite) super.replace(fb, off, len, str, a);
                        }
                    }
                }
        );
    }

    /*
        Utilitário: Aplica uma mascara dinamicamente na entrada de telefone enquanto o usuário digita
        (Suporta: Emergência, Fixo, 0800 e Celulares)
     */
    private void aplicarMascaraTelefone(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(
                new DocumentFilter() {
                    private boolean atualizando = false;

                    public void insertString(FilterBypass fb, int off, String str,
                                             AttributeSet a) throws BadLocationException {
                        if (atualizando) {
                            super.insertString(fb, off, str, a);
                            return;
                        }
                        String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
                        atualizar(fb, (atual + str).replaceAll("\\D", ""));
                    }

                    public void replace(FilterBypass fb, int off, int len, String str,
                                        AttributeSet a) throws BadLocationException {
                        if (atualizando) {
                            super.replace(fb, off, len, str, a);
                            return;
                        }
                        String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
                        String base = atual.replaceAll("\\D", "");
                        String novo = (str != null) ? str.replaceAll("\\D", "") : "";
                        String digits;
                        if (len > 0) {
                            String removido = atual.substring(off, Math.min(off + len, atual.length()));
                            int pos = contarDigitosAte(atual, off);
                            digits = base.substring(0, pos) + novo
                                    + base.substring(Math.min(
                                    pos + removido.replaceAll("\\D", "").length(),
                                    base.length()));
                        } else {
                            digits = base + novo;
                        }
                        atualizar(fb, digits.length() > 11 ? digits.substring(0, 11) : digits);
                    }

                    public void remove(FilterBypass fb, int off, int len)
                            throws BadLocationException {
                        if (atualizando) {
                            super.remove(fb, off, len);
                            return;
                        }
                        String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
                        String base = atual.replaceAll("\\D", "");
                        String removido = atual.substring(off, Math.min(off + len, atual.length()));
                        int pos = contarDigitosAte(atual, off);
                        String digits = base.substring(0, pos)
                                + base.substring(Math.min(
                                pos + removido.replaceAll("\\D", "").length(),
                                base.length()));
                        atualizar(fb, digits);
                    }

                    private void atualizar(FilterBypass fb, String digits)
                            throws BadLocationException {
                        atualizando = true;
                        fb.replace(0, fb.getDocument().getLength(), formatar(digits), null);
                        atualizando = false;
                    }

                    // Algoritmo de formatação em tempo real baseado no tamanho numérico da entrada
                    private String formatar(String d) {
                        if (d.isEmpty()) return "";

                        int n = Math.min(d.length(), 11);
                        d = d.substring(0, n);

                        if (n <= 3) return d; // Números curtos/emergência

                        if (d.startsWith("0800")) { // Canais 0800
                            // Ainda digitando o prefixo 0800
                            if (n <= 7) return d.substring(0, 4) + (n > 4 ? "-" + d.substring(4) : "");
                            // 0800-XXXX (8 dígitos)
                            if (n == 8) return "0800-" + d.substring(4);
                            // 0800-XXXXX (9 dígitos)
                            if (n == 9) return "0800-" + d.substring(4);
                            // Se continuar digitando, trata como telefone normal
                        }

                        // Telefone Fixo
                        if (n <= 6) return "(" + d.substring(0, 2) + ") " + d.substring(2);
                        if (n <= 10) return "(" + d.substring(0, 2) + ") "
                                + d.substring(2, 6) + "-" + d.substring(6);

                        // Celular
                        return "(" + d.substring(0, 2) + ") "
                                + d.substring(2, 7) + "-" + d.substring(7);
                    }

                    private int contarDigitosAte(String s, int off) {
                        int count = 0;
                        for (int i = 0; i < Math.min(off, s.length()); i++)
                            if (Character.isDigit(s.charAt(i))) count++;
                        return count;
                    }
                }
        );
    }

    // Consulta o banco de dados carregando todos os registros na JTable
    private void carregarTabela() {
        mensagemTabelaVazia = "Nenhum contato salvo";
        modeloTabela.setRowCount(0);
        for (Contato c : agenda.listarContatos())
            modeloTabela.addRow(new Object[]{
                    c.getId(), c.getNome(), c.getTelefone(), c.getEmail()
            });
        tabela.repaint();
    }

    // Dispara a pesquisa de termos específicos e altera a tela de feedback caso não existam resultados
    private void buscarContato() {
        String termo = campoBusca.getText().trim();
        if (termo.isEmpty()) {
            carregarTabela();
            return;
        }

        // Reseta sempre antes de qualquer resultado
        mensagemTabelaVazia = "Nome não encontrado";
        modeloTabela.setRowCount(0);

        List<Contato> lista = agenda.buscarContato(termo);
        for (Contato c : lista)
            modeloTabela.addRow(new Object[]{
                    c.getId(), c.getNome(), c.getTelefone(), c.getEmail()
            });

        tabela.repaint();
    }

    // Exibe caixas de alerta padrão de forma centralizada
    private void mostrarAviso(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    // Método principal
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Em caso de erro, mantém o Look and Feel padrão do Java
        }
        SwingUtilities.invokeLater(AgendaTeste::new);
    }
}