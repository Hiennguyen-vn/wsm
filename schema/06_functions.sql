-- Useful functions for business logic

-- Function to get available quantity for a product in a warehouse
CREATE OR REPLACE FUNCTION get_available_qty(
    p_warehouse_id BIGINT,
    p_product_id BIGINT
)
RETURNS DECIMAL(15,3) AS $$
DECLARE
    v_available_qty DECIMAL(15,3);
BEGIN
    SELECT (current_qty - reserved_qty) INTO v_available_qty
    FROM stock_balance
    WHERE warehouse_id = p_warehouse_id 
      AND product_id = p_product_id;
    
    RETURN COALESCE(v_available_qty, 0);
END;
$$ LANGUAGE plpgsql;

-- Function to validate stock event before confirmation
CREATE OR REPLACE FUNCTION validate_stock_event(p_event_id BIGINT)
RETURNS BOOLEAN AS $$
DECLARE
    v_event stock_events%ROWTYPE;
    v_item stock_event_items%ROWTYPE;
    v_available DECIMAL(15,3);
    v_required DECIMAL(15,3);
BEGIN
    SELECT * INTO v_event FROM stock_events WHERE id = p_event_id;
    
    IF v_event.event_type IN ('EXPORT', 'TRANSFER') AND v_event.from_warehouse_id IS NOT NULL THEN
        FOR v_item IN 
            SELECT * FROM stock_event_items WHERE stock_event_id = p_event_id
        LOOP
            v_available := get_available_qty(v_event.from_warehouse_id, v_item.product_id);
            IF v_available < v_item.quantity THEN
                RAISE EXCEPTION 'Insufficient stock for product % in warehouse %. Available: %, Required: %', 
                    v_item.product_id, v_event.from_warehouse_id, v_available, v_item.quantity;
            END IF;
        END LOOP;
    END IF;
    
    RETURN TRUE;
END;
$$ LANGUAGE plpgsql;
