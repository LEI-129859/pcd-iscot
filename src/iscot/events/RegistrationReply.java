package iscot.events;

import java.io.Serializable;

/** Resposta do servidor ao registo: se aceitou a ligação e qual o id do dispositivo. */
public class RegistrationReply implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean aceite;
    private final int idDispositivo;
    private final String mensagem;

    public RegistrationReply(boolean aceite, int idDispositivo, String mensagem) {
        this.aceite = aceite;
        this.idDispositivo = idDispositivo;
        this.mensagem = mensagem;
    }

    public boolean isAceite() { return aceite; }
    public int getIdDispositivo() { return idDispositivo; }
    public String getMensagem() { return mensagem; }

    @Override
    public String toString() {
        return "RegistrationReply[aceite=" + aceite + ", idDispositivo=" + idDispositivo + ", mensagem=" + mensagem + "]";
    }
}
