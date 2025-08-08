package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    // to keep the user detail in mind
    private User user;

    // store all the users from the localDb
    private List<User> userList;

    // get all user data from local db
    private static final String USERS_PATH = "../localDb/users.json";

    // for converting snake case to camelcase
    private ObjectMapper object_mapper = new ObjectMapper();


    // constructor called when ever this service is called
    public UserBookingService(User user1) throws IOException {
        this.user = user1;
        userList = loadUsers();
    }

    public UserBookingService() throws IOException{
       userList = loadUsers();
    }

    public List<User> loadUsers () throws IOException {
        File users = new File(USERS_PATH);
        return object_mapper.readValue(users, new TypeReference<List<User>>() {
        });
    }

    public Boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equalsIgnoreCase(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getPassword());
        }).findFirst();

        return foundUser.isPresent();
    }

    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch (IOException e){
            return Boolean.FALSE;
        }
    }


    private void saveUserListToFile() throws IOException{
        File userFile = new File(USERS_PATH);
        object_mapper.writeValue(userFile, userList);
    }

    public void fetchBooking(){
        user.printTickets();
    }

    public Boolean cancelBooking(String ticketId){
        try {
            Optional<Ticket> ticketToRemove = user.getTicketBooked().stream().filter(ticket -> ticket.getTicketId().equals(ticketId)).findFirst();
            ticketToRemove.ifPresent(ticket -> user.getTicketBooked().remove(ticket));

            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch (IOException e){
            return Boolean.FALSE;
        }
    }

}
