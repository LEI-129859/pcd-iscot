package iscot.events.order;

import iscot.enums.Areas;

public class AreaVentilationOrderEvent extends HighLevelOrderEvent {
    private static final long serialVersionUID = 1L;

    private final boolean ativo;

    public AreaVentilationOrderEvent(Areas area, boolean ativo) {
        super(area);
        this.ativo = ativo;
    }

    public boolean isAtivo() { return ativo; }

    @Override
    public String toString() {
        return super.toString() + ", ativo=" + ativo + "]";
    }
}
