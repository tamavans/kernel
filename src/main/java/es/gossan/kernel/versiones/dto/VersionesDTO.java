package es.gossan.kernel.versiones.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class VersionesDTO extends BasicDTO {

    private static final long serialVersionUID = 2293313475551156803L;

    private String version;
    private Date fecDesde;

}