package com.mycompany.wishiclient.service;

import java.io.IOException;

import com.mycompany.wishiclient.model.Contribution;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;

public class ContributionService {
    public Response contribute(Contribution contribution)
            throws IOException {

        return ClientConnection.sendRequest(
                "ADD_CONTRIBUTION",
                contribution
        );
    }
}
