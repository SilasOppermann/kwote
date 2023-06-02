package backend.Kwote.dtos;

import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
public class CreateProjectDto {
   private String projectName;
   private String projectText;
   private String startDate;
   private String endDate;
   private double searchRadius;
   private Integer addressId;
   private List<String> trades;
}
