package backend.Kwote.dtos;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
public class EditCompanyDto {
    private Integer companyId;
    private String companyName;
    private String homepage;
    private String description;
}
