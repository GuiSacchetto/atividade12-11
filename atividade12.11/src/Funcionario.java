public class Funcionario {
    private String nome;
    private double salarioMensal;
    private final boolean pj;

    public Funcionario(String nome, double salarioMensal) {
        this(nome, salarioMensal, false);
    }

    protected Funcionario(String nome, double salarioMensal, boolean pj) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome deve ser preenchido.");
        }

        if (!Double.isFinite(salarioMensal) || salarioMensal < 0) {
            throw new IllegalArgumentException("O salário deve ser válido e não pode ser negativo.");
        }

        this.nome = nome;
        this.salarioMensal = salarioMensal;
        this.pj = pj;
    }

    public String getNome() {
        return nome;
    }

    public double getSalarioMensal() {
        return salarioMensal;
    }

    public boolean isPJ() {
        return pj;
    }

    protected double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public double calcularBruto() {
        return salarioMensal;
    }

    public double calcularINSS() {
        if (isPJ()) {
            return 0.0;
        }

        double b = calcularBruto();

        if (b > 8475.55) {
            b = 8475.55;
        }

        double inss = 0.0;

        if (b > 4354.27) {
            inss += (b - 4354.27) * 0.14;
            b = 4354.27;
        }

        if (b > 2902.84) {
            inss += (b - 2902.84) * 0.12;
            b = 2902.84;
        }

        if (b > 1621.00) {
            inss += (b - 1621.00) * 0.09;
            b = 1621.00;
        }

        inss += b * 0.075;

        return arredondar(inss);
    }

    public double calcularIRRF() {
        if (isPJ()) {
            return 0.0;
        }

        double bruto = calcularBruto();

        if (bruto <= 5000.00) {
            return 0.0;
        }

        double inss = calcularINSS();
        double deducao = 607.20;

        if (inss > deducao) {
            deducao = inss;
        }

        double base = bruto - deducao;

        if (base < 0) {
            base = 0;
        }

        double imposto = 0.0;

        if (base <= 2428.80) {
            imposto = 0.0;
        } else if (base <= 2826.65) {
            imposto = base * 0.075 - 182.16;
        } else if (base <= 3751.05) {
            imposto = base * 0.15 - 394.16;
        } else if (base <= 4664.68) {
            imposto = base * 0.225 - 675.49;
        } else {
            imposto = base * 0.275 - 908.73;
        }

        if (imposto < 0) {
            imposto = 0;
        }

        imposto = arredondar(imposto);

        double reducao = 0.0;

        if (bruto <= 7350.00) {
            reducao = 978.62 - 0.133145 * bruto;

            if (reducao < 0) {
                reducao = 0;
            }

            reducao = arredondar(reducao);
        }

        double irFinal = imposto - reducao;

        if (irFinal < 0) {
            irFinal = 0;
        }

        return arredondar(irFinal);
    }

    public double calcularFGTS() {
        if (isPJ()) {
            return 0.0;
        }

        return arredondar(calcularBruto() * 0.08);
    }

    public double calcularMEI() {
        if (isPJ()) {
            return 86.05;
        }

        return 0.0;
    }

    public double calcularLiquido() {
        double liquido = calcularBruto()
                - calcularINSS()
                - calcularIRRF()
                - calcularMEI();

        return arredondar(liquido);
    }
}
    
----------------------------------------

    public class FuncionarioPJ extends Funcionario {
    private double valorHora;
    private double horasTrabalhadas;

    public FuncionarioPJ(String nome, double valorHora, double horasTrabalhadas) {
        this(nome, valorHora, horasTrabalhadas, true);
    }

    protected FuncionarioPJ(String nome, double valorHora,
                            double horasTrabalhadas, boolean pj) {
        super(nome, 0.0, pj);

        if (!Double.isFinite(valorHora) || valorHora < 0) {
            throw new IllegalArgumentException("O valor da hora nao pode ser negativo.");
        }

        if (!Double.isFinite(horasTrabalhadas) || horasTrabalhadas < 0) {
            throw new IllegalArgumentException("A quantidade de horas nao pode ser negativa.");
        }

        this.valorHora = valorHora;
        this.horasTrabalhadas = horasTrabalhadas;
    }

    public double getValorHora() {
        return valorHora;
    }

    public double getHorasTrabalhadas() {
        return horasTrabalhadas;
    }

    public double calcularBruto() {
        return arredondar(valorHora * horasTrabalhadas);
    }
}

-------------------------------------

    import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        Locale.setDefault(new Locale("pt", "BR"));

        Funcionario ana = new Funcionario("Ana", 3000.00);
        Funcionario bruno = new Funcionario("Bruno", 6000.00);
        FuncionarioPJ carla = new FuncionarioPJ("Carla", 50.00, 120);
        Professor daniel = new Professor("Daniel", 50.00, 20);
        Professor elisa = new Professor("Elisa", 100.00, 20);

        System.out.println("===== FOLHA DE PAGAMENTO =====");

        mostrarFuncionario(ana);
        mostrarFuncionario(bruno);
        mostrarFuncionario(carla);
        mostrarFuncionario(daniel);
        mostrarFuncionario(elisa);

        System.out.println();
        System.out.println("===== TESTES EXTRAS =====");

        testarSalarioZero();
        testarPJSemHoras();
        testarTetoINSS();
        testarIRRF();
        testarCalculoRepetido(ana);
        testarIndependencia(ana);

        System.out.println();
        System.out.println("===== TESTES DE VALORES NEGATIVOS =====");
        testarValoresNegativos();
    }

    public static void mostrarFuncionario(Funcionario funcionario) {
        String regime = funcionario.isPJ() ? "PJ" : "CLT";

        System.out.println();
        System.out.println("Nome: " + funcionario.getNome());
        System.out.println("Regime: " + regime);
        System.out.printf("Bruto: R$ %.2f%n", funcionario.calcularBruto());
        System.out.printf("INSS: R$ %.2f%n", funcionario.calcularINSS());
        System.out.printf("IRRF: R$ %.2f%n", funcionario.calcularIRRF());
        System.out.printf("FGTS: R$ %.2f%n", funcionario.calcularFGTS());
        System.out.printf("DAS: R$ %.2f%n", funcionario.calcularMEI());
        System.out.printf("Liquido: R$ %.2f%n", funcionario.calcularLiquido());
    }

    public static void testarSalarioZero() {
        Funcionario teste = new Funcionario("Salario Zero", 0);

        System.out.println("CLT com salario zero: liquido = R$ "
                + String.format("%.2f", teste.calcularLiquido()));
    }

    public static void testarPJSemHoras() {
        FuncionarioPJ teste = new FuncionarioPJ("PJ sem horas", 50, 0);

        System.out.println("PJ sem horas: bruto = R$ "
                + String.format("%.2f", teste.calcularBruto())
                + " | DAS = R$ " + String.format("%.2f", teste.calcularMEI())
                + " | liquido = R$ " + String.format("%.2f", teste.calcularLiquido()));
    }

    public static void testarTetoINSS() {
        Funcionario oitoMil = new Funcionario("Teste 8000", 8000);
        Funcionario dezMilQuinhentos = new Funcionario("Teste 10500", 10500);
        Funcionario dozeMil = new Funcionario("Teste 12000", 12000);

        System.out.printf("INSS de R$ 8.000,00: R$ %.2f%n", oitoMil.calcularINSS());
        System.out.printf("INSS de R$ 10.500,00: R$ %.2f%n",
                dezMilQuinhentos.calcularINSS());
        System.out.printf("INSS de R$ 12.000,00: R$ %.2f%n",
                dozeMil.calcularINSS());
    }

    public static void testarIRRF() {
        Funcionario cincoMil = new Funcionario("Teste 5000", 5000);
        Funcionario seisMil = new Funcionario("Teste 6000", 6000);

        System.out.printf("IRRF de R$ 5.000,00: R$ %.2f%n", cincoMil.calcularIRRF());
        System.out.printf("IRRF de R$ 6.000,00: R$ %.2f%n", seisMil.calcularIRRF());
    }

    public static void testarCalculoRepetido(Funcionario funcionario) {
        double primeiro = funcionario.calcularLiquido();
        double segundo = funcionario.calcularLiquido();

        System.out.println("Calculo repetido: "
                + (primeiro == segundo ? "PASSOU" : "FALHOU"));
    }

    public static void testarIndependencia(Funcionario ana) {
        double valorAntes = ana.calcularLiquido();

        Funcionario novoFuncionario = new Funcionario("Novo funcionario", 9000);
        double valorDepois = ana.calcularLiquido();

        System.out.println("Dados de Ana continuam iguais depois de criar outro objeto: "
                + (valorAntes == valorDepois ? "PASSOU" : "FALHOU"));
    }

    public static void testarValoresNegativos() {
        try {
            Funcionario teste = new Funcionario("Negativo", -100);
            System.out.println("Salario negativo: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Salario negativo: PASSOU - " + e.getMessage());
        }

        try {
            FuncionarioPJ teste = new FuncionarioPJ("Hora negativa", -10, 20);
            System.out.println("Valor da hora negativo: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Valor da hora negativo: PASSOU - " + e.getMessage());
        }

        try {
            FuncionarioPJ teste = new FuncionarioPJ("Horas negativas", 50, -2);
            System.out.println("Quantidade de horas negativa: FALHOU");
        } catch (IllegalArgumentException e) {
            System.out.println("Quantidade de horas negativa: PASSOU - " + e.getMessage());
        }
    }
}

---------------------------------------

    public class Professor extends FuncionarioPJ {

    public Professor(String nome, double valorHoraAula, double horasSemanais) {
        super(nome, valorHoraAula, horasSemanais, false);
    }

    @Override
    public double calcularBruto() {
        double horasMensais = getHorasTrabalhadas() * 4.5;
        double remuneracaoAulas = getValorHora() * horasMensais;
        double dsr = remuneracaoAulas / 6.0;

        return arredondar(remuneracaoAulas + dsr);
    }
}

------------------------------------

Reflexao
1. Qual e a diferenca entre classe e objeto? Identifique dois objetos do seu programa.
Classe e como um modelo que define os dados e as funcoes de alguma coisa. Objeto e algo criado a partir desse modelo. No programa, Ana e Bruno sao dois objetos criados a partir da classe Funcionario.
2. O que o construtor garante na criacao? Por que o regime nao tem setter?
O construtor garante que o objeto seja criado com os dados necessarios e verifica se os valores sao validos. O regime nao tem setter porque deve ser definido na criacao e nao pode ser alterado depois.
3. Por que o FGTS aparece no demonstrativo, mas nao reduz o liquido?
Porque o FGTS e um deposito feito pelo empregador. Ele nao e descontado do salario do funcionario, por isso aparece no demonstrativo, mas nao diminui o valor liquido.
4. Qual metodo foi sobrescrito? O que acontece quando o calculo de INSS chama esse metodo em um professor?
O metodo `calcularBruto()` foi sobrescrito nas classes FuncionarioPJ e Professor. Quando o calculo do INSS chama esse metodo em um professor, o Java executa o calculo do bruto do professor, considerando as horas-aula e o DSR.
5. Por que um professor CLT herdar de uma classe chamada FuncionarioPJ causa um problema de modelagem? Sugira um nome ou uma organizacao melhor para compartilhar o calculo por hora, sem precisar implementar.
Isso causa um problema porque o professor desta atividade e CLT, mas herda de uma classe que representa um funcionario PJ. Uma organizacao melhor seria criar uma classe chamada `FuncionarioPorHora`, que poderia ser usada tanto por professores quanto por prestadores PJ.
    


