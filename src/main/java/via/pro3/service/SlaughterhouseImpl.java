package via.pro3.service;

import io.grpc.stub.StreamObserver;
import via.pro3.generated.*;
import via.pro3.model.Animal;
import via.pro3.repositories.AnimalRepository;
import via.pro3.repositories.ProductRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SlaughterhouseImpl extends SlaughterhouseGrpc.SlaughterhouseImplBase {

    private final AnimalRepository animalRepository = new AnimalRepository();
    private final ProductRepository productRepository = new ProductRepository();

    @Override
    public void getAnimalsByProductId(ProductRequest request, StreamObserver<AnimalsResponse> responseObserver) {
        List<Integer> animalIds;
        try {
            animalIds = animalRepository.getAnimalsByProductId(request.getProductId());
        } catch (SQLException e) {
            responseObserver.onError(io.grpc.Status.INTERNAL
                    .withDescription("Database error: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException());
            return;
        }

        AnimalsResponse response = AnimalsResponse.newBuilder()
                .addAllAnimalIds(animalIds)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getProductsByAnimalId(AnimalRequest request, StreamObserver<ProductsResponse> responseObserver) {
        System.out.println("Received request for Animal ID: " + request.getAnimalId());

        List<Integer> productIds;
        try {
            // No conversion needed! getAnimalId() is already an int.
            productIds = productRepository.getProductsByAnimalId(request.getAnimalId());
        } catch (SQLException e) {
            responseObserver.onError(io.grpc.Status.INTERNAL
                    .withDescription("Database error: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException());
            return;
        }

        ProductsResponse response = ProductsResponse.newBuilder()
                .addAllProductIds(productIds)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    public void registerAnimal(Animal animal) throws SQLException {
        animalRepository.save(animal);
    }

    public Animal findByRegistrationNumber(int regNumber) throws SQLException {
        return animalRepository.getByRegistrationNumber(regNumber);
    }

    public List<Animal> findByDate(LocalDate date) throws SQLException {
        return animalRepository.getByDate(date);
    }

    public List<Animal> findByOrigin(String origin) throws SQLException {
        return animalRepository.getByOrigin(origin);
    }
}