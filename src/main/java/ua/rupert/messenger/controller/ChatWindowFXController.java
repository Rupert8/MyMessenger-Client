package ua.rupert.messenger.controller;

import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import ua.rupert.messenger.animations.SideMenuDrawer;
import ua.rupert.messenger.dto.ChatMessageDto;
import ua.rupert.messenger.dto.ShowScreenUserDto;
import ua.rupert.messenger.dto.UserDto;
import ua.rupert.messenger.mapper.MessageMapper;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.service.ChatService;
import ua.rupert.messenger.service.MessageListCellService;
import ua.rupert.messenger.service.UserListCellService;
import ua.rupert.messenger.utils.config.ApiConfig;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ResourceBundle;

@Slf4j
public class ChatWindowFXController implements Initializable {
    private final ObservableList<ShowScreenUserDto> usersList = FXCollections.observableArrayList();
    private final ChatService chatService = new ChatService();
    private final UserDto user = TokenRepository.getUserDto();
    private final MessageMapper messageMapper = new MessageMapper();
    private SideMenuDrawer sideMenuDrawer;
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();


    private String recipientName;

    @FXML
    private TextField searchField;
    @FXML
    private Button burgerMenuButton;
    @FXML
    private TextField messageTextField;
    @FXML
    private Button sendMessageButton;
    @FXML
    private ListView<ShowScreenUserDto> usersListView;
    @FXML
    private VBox chatContainer;
    @FXML
    private ListView<ChatMessageDto> messageListView;
    @FXML
    private Pane overlayPane;
    @FXML
    private VBox sideMenu;
    @FXML
    private StackPane modalLayer;
    @FXML
    private ImageView userIcon;
    @FXML
    private Label ProfileUserName;

    public void sendMessage() {
        String message = messageTextField.getText();

        var myMessage = chatService.sendMessage(user.username(), recipientName, message);
        messageTextField.clear();
        showMyNewMessageOnScreen(myMessage);
    }

    private void showMyNewMessageOnScreen(ChatMessageDto message) {
        messageListView.getItems().add(message);
    }

    public void logout() throws URISyntaxException, IOException, InterruptedException {
        chatService.logout();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configureChatListView();
        configureSearchField();
        sideMenuDrawer = new SideMenuDrawer(sideMenu, overlayPane);
        overlayPane.setOnMouseClicked(event -> hideSideMenu());
    }

    public void initialize() {
        configureSearchField();
        configureChatListView();
    }

    private void configureSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                configureChatListView();
            }
        });
    }

    private void configureChatListView() {
        clearView();
        usersList.setAll(messageMapper.chatDtoToShowUserDto(user.chats()));
        usersListView.setCellFactory(lv -> new UserListCellService());
        usersListView.setItems(usersList);

        usersListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                messageListView.getItems().clear();

                this.recipientName = getRecipientName(newVal.username());

                var chatHistory = loadChatHistory();
                configureMessageListView(chatHistory);
            }
        });
    }

    private void clearView() {
        usersList.clear();
        usersListView.getItems().clear();
    }

    private ObservableList<ChatMessageDto> loadChatHistory() {
        try {
            var userName = TokenRepository.getUserDto().username();
            return chatService.loadChatHistory(userName,this.recipientName);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void searchUsers() throws IOException, InterruptedException {
        var name = searchField.getText();
        var users = chatService.searchUser(name);

        clearView();
        usersList.setAll(messageMapper.searchUserDtoToShowScreenUserDto(users));

    }

    private void configureMessageListView(ObservableList<ChatMessageDto> messages) {
        messageListView.setItems(messages);
        messageListView.setCellFactory(listView -> new MessageListCellService());
    }

    public void showSideMenu() {
        sideMenuDrawer.showMenu();
        setUserImage();
        ProfileUserName.setText(user.firstName() +  " " + user.lastName());
    }

    public void hideSideMenu() {
        sideMenuDrawer.hideMenu();
    }

    public void openProfileWindow() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ua/rupert/messenger/fxml/Profile.fxml"));
        Parent root = loader.load();

        ProfileFXController controller = loader.getController();

        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3);");

        root.setTranslateY(-100);
        modalLayer.getChildren().addAll(overlay, root);
        modalLayer.setVisible(true);

        controller.setMainPain(this.modalLayer);

        root.setScaleX(0.8);
        root.setScaleY(0.8);
        ScaleTransition st = new ScaleTransition(Duration.millis(200), root);
        st.setToX(1.0);
        st.setToY(1.0);
        st.play();
    }

    private void setUserImage() {
        var user = TokenRepository.getUserDto();

        if(user.image() == null) {
            String url = ApiConfig.SERVER_PATH + ApiConfig.AVATAR_PATH + "/" + user.imagePath();
            log.info(url);
            var image = new Image(url, true);
            userIcon.setImage(image);;
            addImageToUserDto(image);
        }else {
            userIcon.setImage(user.image());
        }
    }

    private void addImageToUserDto(Image userImage) {
        UserDto oldUser = TokenRepository.getUserDto();
        var newUser = UserDto.builder()
                .id(oldUser.id())
                .username(oldUser.username())
                .firstName(oldUser.firstName())
                .lastName(oldUser.lastName())
                .imagePath(oldUser.imagePath())
                .chats(oldUser.chats())
                .createdAt(oldUser.createdAt())
                .image(userImage)
                .build();

        TokenRepository.setUserDto(newUser);
    }

    private String getRecipientName(String chatName) {
        return chatName.replaceAll("&" + user.username() , "");
    }

}
