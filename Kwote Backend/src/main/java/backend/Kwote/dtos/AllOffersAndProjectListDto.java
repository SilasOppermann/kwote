package backend.Kwote.dtos;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
@Getter
@Setter
public class AllOffersAndProjectListDto {
    private List <Integer> offeredProjects;
    private List <OfferByCompanyDto> offers;
}
