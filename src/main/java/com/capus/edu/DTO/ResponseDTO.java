package com.capus.edu.DTO;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDTO {

    private String status;        // SUCCESS / ERROR
    private String message;       // human Readable
    private Object data;          // result data (optional)
    private List<String> errors;  // validation errors (optional)



    public ResponseDTO(String status, String message, List<String> errors) {
        this.status = status;
        this.message = message;
        this.data = null;
        this.errors = errors;
    }

    public ResponseDTO(String success, String message, Object data) {
            this.status = success;
            this.data = data;
            this.message = message;
            this.errors = null;
    }





    public static ResponseDTO success(String message, Object data) {
        return new ResponseDTO("SUCCESS", message, data);
    }


    public static ResponseDTO error(String message, List<String> errors) {
        return new ResponseDTO("ERROR", message, errors);
    }



}
