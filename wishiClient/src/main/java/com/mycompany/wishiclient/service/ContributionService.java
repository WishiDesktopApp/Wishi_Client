package com.mycompany.wishiclient.service;

import java.io.IOException;
import java.util.List;

import com.mycompany.wishiclient.model.Contribution;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;

public class ContributionService {
    public Response contribute(Contribution contribution)
            throws IOException {

        return ClientConnection.sendRequest(Actions.ADD_CONTRIBUTION, contribution);
    }

    public List<Contribution> getWishContributions(int wishId) throws IOException {
        Response response = ClientConnection.sendRequest(
                Actions.GET_WISH_CONTRIBUTIONS,
                wishId
        );

        if (response == null || !response.isSuccess()) {
            String message = response == null
                    ? "The server returned no contribution data."
                    : response.getMessage();
            throw new IOException(message == null || message.isBlank()
                    ? "Could not load wish contributions."
                    : message);
        }

        Contribution[] contributions = ClientConnection.fromJson(
                response.getData(),
                Contribution[].class
        );
        return contributions == null ? List.of() : List.of(contributions);
    }
}
