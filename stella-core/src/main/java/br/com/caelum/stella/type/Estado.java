package br.com.caelum.stella.type;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.validation.Validator;
import br.com.caelum.stella.validation.ie.IEAcreValidator;
import br.com.caelum.stella.validation.ie.IEAlagoasValidator;
import br.com.caelum.stella.validation.ie.IEAmapaValidator;
import br.com.caelum.stella.validation.ie.IEAmazonasValidator;
import br.com.caelum.stella.validation.ie.IEBahiaValidator;
import br.com.caelum.stella.validation.ie.IECearaValidator;
import br.com.caelum.stella.validation.ie.IEDistritoFederalValidator;
import br.com.caelum.stella.validation.ie.IEEspiritoSantoValidator;
import br.com.caelum.stella.validation.ie.IEGoiasValidator;
import br.com.caelum.stella.validation.ie.IEMaranhaoValidator;
import br.com.caelum.stella.validation.ie.IEMatoGrossoDoSulValidator;
import br.com.caelum.stella.validation.ie.IEMatoGrossoValidator;
import br.com.caelum.stella.validation.ie.IEMinasGeraisValidator;
import br.com.caelum.stella.validation.ie.IEParaValidator;
import br.com.caelum.stella.validation.ie.IEParaibaValidator;
import br.com.caelum.stella.validation.ie.IEParanaValidator;
import br.com.caelum.stella.validation.ie.IEPernambucoValidator;
import br.com.caelum.stella.validation.ie.IEPiauiValidator;
import br.com.caelum.stella.validation.ie.IERioDeJaneiroValidator;
import br.com.caelum.stella.validation.ie.IERioGrandeDoNorteValidator;
import br.com.caelum.stella.validation.ie.IERioGrandeDoSulValidator;
import br.com.caelum.stella.validation.ie.IERondoniaValidator;
import br.com.caelum.stella.validation.ie.IERoraimaValidator;
import br.com.caelum.stella.validation.ie.IESantaCatarinaValidator;
import br.com.caelum.stella.validation.ie.IESaoPauloValidator;
import br.com.caelum.stella.validation.ie.IESergipeValidator;
import br.com.caelum.stella.validation.ie.IETocantinsValidator;

/**
 * Respresenta um estado brasileiro, ou o Destrito Federal.
 * 
 * @author leobessa
 * @author <a href="mailto:hprange@gmail.com">Henrique Prange</a>
 */
public enum Estado {

    AC(12, "24"),
    AL(27, "17"),
    AP(16, "25"),
    AM(13, "22"),
    BA(29, "05"),
    CE(23, "07"),
    DF(53, "20"),
    ES(32, "14"),
    GO(52, "10"),
    MA(21, "11"),
    MT(51, "18"),
    MS(50, "19"),
    MG(31, "02"),
    PA(15, "13"),
    PB(25, "12"),
    PR(41, "06"),
    PE(26, "08"),
    PI(22, "15"),
    RJ(33, "03"),
    RN(24, "16"),
    RS(43, "04"),
    RO(11, "23"),
    RR(14, "26"),
    SC(42, "09"),
    SP(35, "01"),
    SE(28, "21"),
    TO(17, "27");

    //@ public static invariant AC != null;
    //@ public static invariant AL != null;
    //@ public static invariant AP != null;
    //@ public static invariant AM != null;
    //@ public static invariant BA != null;
    //@ public static invariant CE != null;
    //@ public static invariant DF != null;
    //@ public static invariant ES != null;
    //@ public static invariant GO != null;
    //@ public static invariant MA != null;
    //@ public static invariant MT != null;
    //@ public static invariant MS != null;
    //@ public static invariant MG != null;
    //@ public static invariant PA != null;
    //@ public static invariant PB != null;
    //@ public static invariant PR != null;
    //@ public static invariant PE != null;
    //@ public static invariant PI != null;
    //@ public static invariant RJ != null;
    //@ public static invariant RN != null;
    //@ public static invariant RS != null;
    //@ public static invariant RO != null;
    //@ public static invariant RR != null;
    //@ public static invariant SC != null;
    //@ public static invariant SP != null;
    //@ public static invariant SE != null;
    //@ public static invariant TO != null;

    private final /*@ spec_public @*/ int codigoIBGE;

    private final /*@ spec_public @*/ String codigoEleitoral;

    //@ public invariant this.codigoEleitoral != null;

    /**
     * Retorna um validador de Inscrição Estadual.
     * 
     * @param messageProducer
     *            um produtor de mensagens.
     * @param isFormatted
     *            indicando se o validador deve considerar as cadeias como
     *            formatadas.
     * @return Validador de Inscrição Estudual correspondente.
     */
    /*@
      @ public behavior
      @   requires messageProducer != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    public Validator<String> getIEValidator(MessageProducer messageProducer, boolean isFormatted) {
        switch (this) {
        case AC:
            return new IEAcreValidator(messageProducer, isFormatted);
        case AL:
            return new IEAlagoasValidator(messageProducer, isFormatted);
        case AP:
            return new IEAmapaValidator(messageProducer, isFormatted);
        case AM:
            return new IEAmazonasValidator(messageProducer, isFormatted);
        case BA:
            return new IEBahiaValidator(messageProducer, isFormatted);
        case CE:
            return new IECearaValidator(messageProducer, isFormatted);
        case DF:
            return new IEDistritoFederalValidator(messageProducer, isFormatted);
        case ES:
            return new IEEspiritoSantoValidator(messageProducer, isFormatted);
        case GO:
            return new IEGoiasValidator(messageProducer, isFormatted);
        case MA:
            return new IEMaranhaoValidator(messageProducer, isFormatted);
        case MT:
            return new IEMatoGrossoValidator(messageProducer, isFormatted);
        case MS:
            return new IEMatoGrossoDoSulValidator(messageProducer, isFormatted);
        case MG:
            return new IEMinasGeraisValidator(messageProducer, isFormatted);
        case PA:
            return new IEParaValidator(messageProducer, isFormatted);
        case PB:
            return new IEParaibaValidator(messageProducer, isFormatted);
        case PR:
            return new IEParanaValidator(messageProducer, isFormatted);
        case PE:
            return new IEPernambucoValidator(messageProducer, isFormatted);
        case PI:
            return new IEPiauiValidator(messageProducer, isFormatted);
        case RJ:
            return new IERioDeJaneiroValidator(messageProducer, isFormatted);
        case RN:
            return new IERioGrandeDoNorteValidator(messageProducer, isFormatted);
        case RS:
            return new IERioGrandeDoSulValidator(messageProducer, isFormatted);
        case RO:
            return new IERondoniaValidator(messageProducer, isFormatted);
        case RR:
            return new IERoraimaValidator(messageProducer, isFormatted);
        case SC:
            return new IESantaCatarinaValidator(messageProducer, isFormatted);
        case SP:
            return new IESaoPauloValidator(messageProducer, isFormatted);
        case SE:
            return new IESergipeValidator(messageProducer, isFormatted);
        case TO:
            return new IETocantinsValidator(messageProducer, isFormatted);
        default:
            throw new IllegalStateException("Estado desconhecido");
        }
    }

    /*@
      @ private normal_behavior
      @   requires codigoEleitoral != null;
      @   assignable \nothing;
      @   ensures this.codigoIBGE == codigoIBGE;
      @   ensures this.codigoEleitoral == codigoEleitoral;
      @*/
    //@ pure
    private Estado(int codigoIBGE, String codigoEleitoral) {
        this.codigoIBGE = codigoIBGE;
        this.codigoEleitoral = codigoEleitoral;
    }

    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures \result == this.codigoIBGE;
      @*/
    //@ spec_pure
    public int getCodigoIBGE() {
        return codigoIBGE;
    }

    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures \result == this.codigoEleitoral;
      @   ensures \result != null;
      @*/
    //@ spec_pure
    public String getCodigoEleitoral() {
        return codigoEleitoral;
    }

    /**
     * A região do território brasileiro em que esse estado está localizado.
     *
     * @return Retorna a região em que esse estado está localizado.
     */
    /*@
      @ public behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    public Regiao regiao() {
        Regiao[] regioes = Regiao.values();
        /*@
          @ loop_invariant 0 <= i && i <= regioes.length;
          @ loop_assignable i;
          @ decreases regioes.length - i;
          @*/
        for (int i = 0; i < regioes.length; i++) {
            /*@ nullable @*/ Regiao regiao = regioes[i];
            if (regiao != null && regiao.compostaPor(this)) {
                return regiao;
            }
        }

        throw new IllegalStateException("Não foi possível determinar a região do estado");
    }

    /**
     * Verifica se esse estado está localizado na região informada.
     *
     * @param regiao Uma das regiões do território brasileiro.
     * @return Retorna {@code true} se esse estado pertencer à região informada ou {@code false} caso contrário.
     */
    /*@
      @ public behavior
      @   assignable \everything;
      @   ensures (regiao == null) ==> !\result;
      @   signals_only RuntimeException;
      @*/
    public boolean localizadoEm(/*@ nullable @*/ Regiao regiao) {
        return regiao() == regiao;
    }

    /*@
      @ public exceptional_behavior
      @   requires codigo == null;
      @   assignable \nothing;
      @   signals_only IllegalStateException;
      @ also
      @ public behavior
      @   requires codigo != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures \result.codigoEleitoral.equals(codigo);
      @   signals_only RuntimeException;
      @*/
    public static Estado deCodigoEleitoral(/*@ nullable @*/ String codigo) {
        if (codigo == null) {
            throw new IllegalStateException("Não foi possível determinar o estado a partir do código eleitoral null");
        }

        Estado[] estados = Estado.values();
        /*@
          @ loop_invariant 0 <= i && i <= estados.length;
          @ loop_assignable i;
          @ decreases estados.length - i;
          @*/
        for (int i = 0; i < estados.length; i++) {
            /*@ nullable @*/ Estado estado = estados[i];
            if (estado != null && estado.getCodigoEleitoral().equals(codigo)) {
                return estado;
            }
        }

        throw new IllegalStateException("Não foi possível determinar o estado a partir do código eleitoral");
    }
}
