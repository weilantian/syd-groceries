import { Box, Heading, Button, Card, Divider } from "@chakra-ui/react";

import { LockIcon } from "@chakra-ui/icons";
import { useEffect, useState } from "react";

const PAYMENT_DOMAIN = "http://localhost:8081/payment/pay";

const SydPayWidget = ({ invoiceId }) => {
  const [redirectLink, setRedirectLink] = useState("");

  useEffect(() => {
    setRedirectLink(window.location.href);
  }, []);

  return (
    <Button
      as={"a"}
      href={`${PAYMENT_DOMAIN}/${invoiceId}?redirect=${redirectLink}`}
      colorScheme="blue"
      leftIcon={<LockIcon />}
    >
      Pay with Sydney Bank System
    </Button>
  );
};

export default SydPayWidget;
