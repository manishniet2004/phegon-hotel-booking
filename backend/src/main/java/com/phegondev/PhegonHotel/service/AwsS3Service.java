// package com.phegondev.PhegonHotel.service;

// import com.amazonaws.auth.AWSStaticCredentialsProvider;
// import com.amazonaws.auth.BasicAWSCredentials;
// import com.amazonaws.regions.Regions;
// import com.amazonaws.services.s3.AmazonS3;
// import com.amazonaws.services.s3.AmazonS3ClientBuilder;
// import com.amazonaws.services.s3.model.ObjectMetadata;
// import com.amazonaws.services.s3.model.PutObjectRequest;
// import com.phegondev.PhegonHotel.exception.OurException;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import java.io.InputStream;

// @Service
// public class AwsS3Service {

//     //    private final String bucketName = "phegon-hotel-images";
//     private final String bucketName = "phegon-hotel-mongo";

//     @Value("${aws.s3.access.key}")
//     private String awsS3AccessKey;

//     @Value("${aws.s3.secret.key}")
//     private String awsS3SecretKey;

//     public String saveImageToS3(MultipartFile photo) {
//         String s3LocationImage = null;

//         try {

//             String s3Filename = photo.getOriginalFilename();

//             BasicAWSCredentials awsCredentials = new BasicAWSCredentials(awsS3AccessKey, awsS3SecretKey);
//             AmazonS3 s3Client = AmazonS3ClientBuilder.standard()
//                     .withCredentials(new AWSStaticCredentialsProvider(awsCredentials))
//                     .withRegion(Regions.US_EAST_2)
//                     .build();

//             InputStream inputStream = photo.getInputStream();

//             ObjectMetadata metadata = new ObjectMetadata();
//             metadata.setContentType("image/jpeg");

//             PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, s3Filename, inputStream, metadata);
//             s3Client.putObject(putObjectRequest);
//             return "https://" + bucketName + ".s3.amazonaws.com/" + s3Filename;

//         } catch (Exception e) {
//             e.printStackTrace();
//             throw new OurException("Unable to upload image to s3 bucket" + e.getMessage());
//         }
//     }
// }

package com.phegondev.PhegonHotel.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.phegondev.PhegonHotel.exception.OurException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class AwsS3Service {

    private final Cloudinary cloudinary;

    public AwsS3Service(
            @Value("${CLOUDINARY_CLOUD_NAME}") String cloudName,
            @Value("${CLOUDINARY_API_KEY}") String apiKey,
            @Value("${CLOUDINARY_API_SECRET}") String apiSecret) {
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true));
    }

    public String saveImageToS3(MultipartFile photo) {
        try {
            if (photo == null || photo.isEmpty()) {
                throw new OurException("Photo file is empty or missing");
            }

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    photo.getBytes(),
                    ObjectUtils.asMap("folder", "phegon-hotel/rooms"));

            Object secureUrl = uploadResult.get("secure_url");
            if (secureUrl == null) {
                throw new OurException("Cloudinary did not return a secure_url");
            }

            return secureUrl.toString();
        } catch (Exception e) {
            e.printStackTrace();
            throw new OurException("Unable to upload image: " + e.getMessage());
        }
    }
}
