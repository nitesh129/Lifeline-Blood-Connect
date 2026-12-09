-- Supports the bounding-box donor search: equality/IN on blood group and the two flags,
-- then a range scan on latitude. (V1 and V2 are already applied and must never be edited.)
CREATE INDEX idx_donors_geo ON donors (blood_group, active, available, latitude);