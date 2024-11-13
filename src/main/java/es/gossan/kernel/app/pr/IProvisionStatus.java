package es.gossan.kernel.app.pr;

import es.gossan.common.dto.app.pr.ProvisionEnum;

public interface IProvisionStatus {
    boolean isActive(ProvisionEnum provision);
}
