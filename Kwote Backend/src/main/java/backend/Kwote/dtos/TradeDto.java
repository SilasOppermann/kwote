package backend.Kwote.dtos;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
public class TradeDto {
   private int tradeId;
   private String trade;
   private String bannerImageUrl;
   String iconName;
   String cheekyName;
   Boolean valid;

   private Instant createdAt;
   private Instant updatedAt;






}
