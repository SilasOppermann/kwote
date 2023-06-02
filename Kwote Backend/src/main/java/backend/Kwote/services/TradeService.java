package backend.Kwote.services;

import backend.Kwote.dtos.TradeDto;
import backend.Kwote.dtos.TradeListDto;
import backend.Kwote.dtos.TradePostDto;
import backend.Kwote.entities.CompanyEntity;
import backend.Kwote.entities.ProjectEntity;
import backend.Kwote.entities.TradeEntity;
import backend.Kwote.repositories.CompanyCrudRepository;
import backend.Kwote.repositories.ProjectCrudRepository;
import backend.Kwote.repositories.TradeCrudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;

import java.util.ArrayList;
import java.util.List;

@Service
public class TradeService {
    @Autowired
    TradeCrudRepository tradeCrudRepository;
    @Autowired
    CompanyCrudRepository companyCrudRepository;
    @Autowired
    ProjectCrudRepository projectCrudRepository;

    public TradePostDto postTrade(TradePostDto tradePostDto) {
        TradeEntity tradeEntity = new TradeEntity()
                .trade(tradePostDto.getTrade());

        //kleiner Hack damit wir von Postman aus Trades befüllen können
        if(tradePostDto.getValid() == null || !tradePostDto.getValid()) {
            tradeEntity.valid(false);
        } else {
            tradeEntity.valid(true);
        }

        tradeCrudRepository.save(
                tradeEntity
        );
        return TradePostDto.builder()
                .trade(tradeEntity.trade())
                .valid(tradeEntity.valid())
                .build();
    }

    public List<TradeDto> getTrades() {
        Iterable<TradeEntity> tradeEntityIterable = tradeCrudRepository.findAll();

        List<TradeDto> tradeDtoList = new ArrayList<>();

        for (TradeEntity tradeEntity : tradeEntityIterable) {
            tradeDtoList.add(
                     TradeDto.builder()
                             .tradeId(tradeEntity.tradeId())
                             .trade(tradeEntity.trade())
                             .cheekyName(tradeEntity.cheekyName())
                             .iconName(tradeEntity.iconName())
                             .bannerImageUrl(tradeEntity.bannerImageUrl())
                             .valid(tradeEntity.valid())
                             .createdAt(tradeEntity.createdAt())
                             .updatedAt(tradeEntity.updatedAt())
                             .build());

        }
        return tradeDtoList;
    }

    public TradeListDto getValidTrades() {
        Iterable<TradeEntity> tradeEntityIterable = tradeCrudRepository.findAllByValidIsTrue();
        TradeListDto tradeListDto = TradeListDto.builder()
                .tradeList(new ArrayList<>())
                .build();

        for (TradeEntity tradeEntity : tradeEntityIterable) {
            tradeListDto.getTradeList().add(tradeEntity.trade());
        }
        return tradeListDto;
    }

    public ResponseEntity<?> deleteTrade(Integer tradeId) {
        TradeEntity tradeEntity = tradeCrudRepository.findById(tradeId).get();

        if(!projectCrudRepository.findProjectEntitiesByTradeEntityList(tradeEntity).isEmpty()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } else if(!companyCrudRepository.findByTradeEntityList(tradeEntity).isEmpty()) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } else {
            tradeCrudRepository.deleteById(tradeId);
        return new ResponseEntity<>(HttpStatus.OK);
        }
    }

    TradeDto convertTradeEntityToTradeDto(TradeEntity tradeEntity) {
        return TradeDto.builder()
                .tradeId(tradeEntity.tradeId())
                .trade(tradeEntity.trade())
                .updatedAt(tradeEntity.updatedAt())
                .valid(tradeEntity.valid())
                .createdAt(tradeEntity.createdAt())
                .bannerImageUrl(tradeEntity.bannerImageUrl())
                .cheekyName(tradeEntity.cheekyName())
                .iconName(tradeEntity.iconName())
                .build();
    }
    public TradeDto updateTrade(TradeDto tradeDto) {
        TradeEntity tradeEntity = tradeCrudRepository.findById(tradeDto.getTradeId()).get();
        tradeCrudRepository.save(createTradeEntityFromTradeDto(tradeDto, tradeEntity));
        return convertTradeEntityToTradeDto(tradeEntity);

    }

    //Fügt je nach Entity dem Project/der Company Trades aus einer Liste hinzu. Falls Trade noch nicht vorhanden, wird dieser erstellt.
    public void addTradesToEntity(List<String> tradeList, Object object) {
        for (String tradeItem : tradeList) {
            if (tradeCrudRepository.findByTrade(tradeItem).isEmpty()) {
                tradeCrudRepository.save(new TradeEntity()

                        .trade(tradeItem));
            }

            TradeEntity tradeEntity = tradeCrudRepository.findByTrade(tradeItem).get();

            if (object instanceof CompanyEntity) {
                ((CompanyEntity) object).tradeEntityList().add(tradeEntity);
                tradeEntity.companyEntityList().add((CompanyEntity) object);
                companyCrudRepository.save((CompanyEntity) object);
                tradeCrudRepository.save(tradeEntity);

            } else if (object instanceof ProjectEntity) {
                ((ProjectEntity) object).tradeEntityList().add(tradeEntity);
                tradeEntity.projectEntityList().add((ProjectEntity) object);
                projectCrudRepository.save((ProjectEntity) object);
                tradeCrudRepository.save(tradeEntity);
            }
        }
    }

    public TradeEntity createTradeEntityFromTradeDto(TradeDto tradeDto, TradeEntity tradeEntity) {
       return tradeEntity.trade(tradeDto.getTrade())
                .valid(tradeDto.getValid())
                .bannerImageUrl(tradeDto.getBannerImageUrl())
                .cheekyName(tradeDto.getCheekyName())
                .iconName(tradeDto.getIconName());

    }


}