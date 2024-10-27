import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import OrderService from "../services/order.service";

import SydPayWidget from "../sydney-pay-sdk/components/pay-widget";
import {
  Button,
  Divider,
  Heading,
  Spinner,
  Text,
  HStack,
} from "@chakra-ui/react";
import { useQuery } from "@tanstack/react-query";

const Order = () => {
  const { id } = useParams();
  const [encounteredError, setEncounteredError] = useState(false);

  const { data, refetch, isError, error } = useQuery({
    queryKey: ["order", id],
    queryFn: async () => await OrderService.getOrder(id),
    refetchInterval: encounteredError ? false : 1000,
    retry: false,
  });

  useEffect(() => {
    if (isError) setEncounteredError(true);
  }, [isError]);

  if (encounteredError) {
    return (
      <div className="">
        <h4>We encountered an error while fetching order detail.</h4>
        <p>{error?.message}</p>
        <Button onClick={() => window.location.reload()}>Retry</Button>
      </div>
    );
  }

  if (!data) {
    return <div>Loading... {JSON.stringify(isError)}</div>;
  }

  const { orderId, product, quantity, amount, status, invoiceId } = data;

  return (
    <div className="">
      <h4>Order</h4>

      <div>
        <label>
          <strong>Order ID:</strong>
        </label>{" "}
        {orderId}
      </div>
      <div>
        <label>
          <strong>Product:</strong>
        </label>{" "}
        {product.name}
      </div>
      <div>
        <label>
          <strong>Quantity:</strong>
        </label>{" "}
        {quantity}
      </div>
      <div>
        <label>
          <strong>Amount:</strong>
        </label>{" "}
        {amount}
      </div>
      <div>
        <label>
          <strong>Status:</strong>
        </label>{" "}
        {status !== "FAILED" ? status : "CANCELED"}
      </div>

      <HStack mt={2}>
        <Button onClick={refetch}>Refresh</Button>
        {status === "PENDING" && (
          <Button
            onClick={async () => {
              const userWell = window.confirm(
                "Are you sure you would like to cancel the order?"
              );
              if (!userWell) return;
              await OrderService.cancelOrder(id);
              refetch();
            }}
            colorScheme="orange"
            variant="outline"
          >
            Cancel Order
          </Button>
        )}
      </HStack>

      {status === "PENDING" && (
        <>
          <Divider />

          <div>
            {!data.invoiceId ? (
              <div>
                <Heading>Payment</Heading>

                <Spinner />

                <Text>The payment is still being prepared, please wait...</Text>
              </div>
            ) : (
              <HStack>
                <SydPayWidget invoiceId={invoiceId} />
              </HStack>
            )}
          </div>
        </>
      )}
    </div>
  );
};

export default Order;
